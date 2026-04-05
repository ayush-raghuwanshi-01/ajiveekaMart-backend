package com.mapit.sup.service.impl;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mapit.sup.service.UnipayDisbursementService;
import com.mapit.sup.trade.config.UniPayProperties;
import com.mapit.sup.trade.dto.PushSanctionOrderResponse;
import com.mapit.sup.trade.dto.UnipayBaseResponse;
import com.mapit.sup.trade.dto.UnipayBeneficiaryResponseDto;
import com.mapit.sup.trade.dto.UnipaySanctionStatusDto;
import com.mapit.sup.trade.dto.UnipaySsoRedirectResponse;
import com.mapit.sup.trade.dto.UnipaySyncStatusResponse;
import com.mapit.sup.trade.dto.UnipayTokenResult;
import com.mapit.sup.trade.entity.SanctionOrderMaster;
import com.mapit.sup.trade.entity.SanctionOrderMemberDetail;
import com.mapit.sup.trade.entity.UnipayApiLog;
import com.mapit.sup.trade.exception.UnipayIntegrationException;
import com.mapit.sup.trade.repository.SanctionOrderMasterRepository;
import com.mapit.sup.trade.repository.SanctionOrderMemberDetailRepository;
import com.mapit.sup.trade.repository.UnipayApiLogRepository;
import com.mapit.sup.trade.service.UnipayAuthService;
import com.mapit.sup.trade.service.UnipayUserKeyResolverService;

@Service
public class UnipayDisbursementServiceImpl implements UnipayDisbursementService {

	private static final Logger log = LoggerFactory.getLogger(UnipayDisbursementServiceImpl.class);
	private static final DateTimeFormatter UNIPAY_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final Integer DEFAULT_PAYMENT_MODE = 1;
	private static final Integer DEFAULT_SO_TYPE = 1;
	private static final Integer DEFAULT_FREQUENCY_VALUE = 1;
	private static final String DEFAULT_CATEGORY_ID = "1";
	private static final String DEFAULT_SUB_CATEGORY_ID = "1";
	private static final Long DEFAULT_DEMOGRAPHY_ID = 20L;
	private static final String DEFAULT_DESCRIPTION = "Aajiveekamart Payment Disbursment";

    private final RestTemplate unipayRestTemplate; 
    private final UniPayProperties uniPayProperties;
    private final UnipayAuthService unipayAuthService;
    private final UnipayUserKeyResolverService unipayUserKeyResolverService;
    private final SanctionOrderMasterRepository sanctionOrderMasterRepository;
    private final SanctionOrderMemberDetailRepository sanctionOrderMemberDetailRepository;
    private final UnipayApiLogRepository unipayApiLogRepository;
    private final ObjectMapper objectMapper;

    public UnipayDisbursementServiceImpl(
            @Qualifier("unipayRestTemplate") RestTemplate unipayRestTemplate,
            UniPayProperties uniPayProperties,
            UnipayAuthService unipayAuthService,
            UnipayUserKeyResolverService unipayUserKeyResolverService,
            SanctionOrderMasterRepository sanctionOrderMasterRepository,
            SanctionOrderMemberDetailRepository sanctionOrderMemberDetailRepository,
            UnipayApiLogRepository unipayApiLogRepository,
            ObjectMapper objectMapper) {
        this.unipayRestTemplate = unipayRestTemplate;
        this.uniPayProperties = uniPayProperties;
        this.unipayAuthService = unipayAuthService;
        this.unipayUserKeyResolverService = unipayUserKeyResolverService;
        this.sanctionOrderMasterRepository = sanctionOrderMasterRepository;
        this.sanctionOrderMemberDetailRepository = sanctionOrderMemberDetailRepository;
        this.unipayApiLogRepository = unipayApiLogRepository;
        this.objectMapper = objectMapper;
    }
    
    
    @Override
    @Transactional
    public PushSanctionOrderResponse pushSanctionOrderToUnipay(Long sanctionOrderNumber, String pushedBy) {
        PushSanctionOrderResponse response = new PushSanctionOrderResponse();
        response.setSanctionOrderNumber(sanctionOrderNumber);

        validatePushConfig();

        String actor = unipayUserKeyResolverService.resolveAuditUsername(pushedBy);
        String userKey = unipayUserKeyResolverService.resolvePushUserKey(actor);

        SanctionOrderMaster master = sanctionOrderMasterRepository.findBySanctionOrderNumber(sanctionOrderNumber)
                .orElseThrow(() -> new UnipayIntegrationException("Sanction order not found: " + sanctionOrderNumber));

        List<SanctionOrderMemberDetail> details =
                sanctionOrderMemberDetailRepository.findBySanctionOrderNumber(sanctionOrderNumber);

        if (details == null || details.isEmpty()) {
            throw new UnipayIntegrationException("No beneficiary rows found for sanction order: " + sanctionOrderNumber);
        }

        String existingPushStatus = safe(master.getPushStatus());
        if ("SUCCESS".equalsIgnoreCase(existingPushStatus) || "PUSHED".equalsIgnoreCase(existingPushStatus)) {
            response.setSuccess(true);
            response.setPushStatus(existingPushStatus);
            response.setMessage("Sanction order is already pushed to UniPay");
            return response;
        }
        normalizeUnipayFields(master, details);
        sanctionOrderMasterRepository.save(master);
        sanctionOrderMemberDetailRepository.saveAll(details);

        String xmlPayload = buildSaveSanctionOrderXml(master, details);
        String token = unipayAuthService.getValidToken(userKey);
        String url = normalizeBaseUrl(uniPayProperties.getBaseUrl()) + "/api/Payments/Save_Sanction_Orders";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_XML);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN, MediaType.ALL));

        HttpEntity<String> requestEntity = new HttpEntity<>(xmlPayload, headers);

        log.info("UniPay Push Request Start | SO={} | Actor={} | URL={}", sanctionOrderNumber, actor, url);
        log.info("UniPay Push Request Payload | SO={} | XML={}", sanctionOrderNumber, xmlPayload);

        try {
            ResponseEntity<String> apiResponse = unipayRestTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            String rawResponse = apiResponse.getBody();
            log.info("UniPay Push Raw Response | SO={} | Status={} | Body={}",
                    sanctionOrderNumber,
                    apiResponse.getStatusCode().value(),
                    rawResponse);

            if (isBlank(rawResponse)) {
                markPushFailed(master, xmlPayload, "Empty response received from UniPay", actor);
                saveApiLog(master.getSanctionOrderNumber(), null, "SAVE_SANCTION_ORDER", "POST", url,
                        xmlPayload, null, null, String.valueOf(apiResponse.getStatusCode().value()), "FAILED", false,
                        "Empty response received from UniPay", actor);
                throw new UnipayIntegrationException("Empty response received from UniPay");
            }

            UnipayBaseResponse body = objectMapper.readValue(rawResponse, UnipayBaseResponse.class);

            if (Boolean.TRUE.equals(body.getIsSuccess())) {
                master.setRequestXml(xmlPayload);
                master.setPlainRequestXml(xmlPayload);
                master.setPushStatus("SUCCESS");
                master.setUnipayMessage(body.getMessage());
                master.setResponseJson(rawResponse);
                master.setPushedAt(LocalDateTime.now());
                master.setModifiedAt(LocalDateTime.now());
                master.setModifiedBy(defaultString(actor, "SYSTEM"));
                sanctionOrderMasterRepository.save(master);

                saveApiLog(master.getSanctionOrderNumber(), null, "SAVE_SANCTION_ORDER", "POST", url,
                        xmlPayload, null, rawResponse, String.valueOf(apiResponse.getStatusCode().value()), "SUCCESS", true,
                        body.getMessage(), actor);

                response.setSuccess(true);
                response.setPushStatus("SUCCESS");
                response.setMessage(body.getMessage());
                response.setUnipayResponse(rawResponse);
                return response;
            }

            markPushFailed(master, xmlPayload, safe(body.getMessage()), actor);

            saveApiLog(master.getSanctionOrderNumber(), null, "SAVE_SANCTION_ORDER", "POST", url,
                    xmlPayload, null, rawResponse, String.valueOf(apiResponse.getStatusCode().value()), "FAILED", false,
                    body.getMessage(), actor);

            response.setSuccess(false);
            response.setPushStatus("FAILED");
            response.setMessage(body.getMessage());
            response.setUnipayResponse(rawResponse);
            return response;

        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            String rawErrorBody = e.getResponseBodyAsString();

            log.error("UniPay Push HTTP Error | SO={} | Status={} | Body={}",
                    sanctionOrderNumber,
                    e.getStatusCode().value(),
                    rawErrorBody);

            String errorMessage = e.getMessage();

            try {
                if (!isBlank(rawErrorBody)) {
                    UnipayBaseResponse errorResponse = objectMapper.readValue(rawErrorBody, UnipayBaseResponse.class);
                    if (!isBlank(errorResponse.getMessage())) {
                        errorMessage = errorResponse.getMessage();
                    }
                }
            } catch (Exception parseEx) {
                log.warn("Unable to parse UniPay error response JSON | SO={} | Error={}",
                        sanctionOrderNumber, parseEx.getMessage());
            }

            markPushFailed(master, xmlPayload, errorMessage, actor);

            saveApiLog(master.getSanctionOrderNumber(), null, "SAVE_SANCTION_ORDER", "POST", url,
                    xmlPayload, null, rawErrorBody, String.valueOf(e.getStatusCode().value()), "FAILED", false,
                    errorMessage, actor);

            response.setSuccess(false);
            response.setPushStatus("FAILED");
            response.setMessage(errorMessage);
            response.setUnipayResponse(rawErrorBody);
            return response;

        } catch (Exception e) {
            log.error("UniPay Push Unexpected Error | SO={} | Error={}", sanctionOrderNumber, e.getMessage(), e);

            markPushFailed(master, xmlPayload, e.getMessage(), actor);

            saveApiLog(master.getSanctionOrderNumber(), null, "SAVE_SANCTION_ORDER", "POST", url,
                    xmlPayload, null, null, "500", "FAILED", false,
                    e.getMessage(), actor);

            throw new UnipayIntegrationException("Failed to push sanction order to UniPay", e);
        }
    }

	/*
	 * @Override
	 * 
	 * @Transactional public PushSanctionOrderResponse
	 * pushSanctionOrderToUnipay(Long sanctionOrderNumber, String pushedBy) {
	 * PushSanctionOrderResponse response = new PushSanctionOrderResponse();
	 * response.setSanctionOrderNumber(sanctionOrderNumber);
	 * 
	 * validatePushConfig();
	 * 
	 * String actor = unipayUserKeyResolverService.resolveAuditUsername(pushedBy);
	 * String userKey = unipayUserKeyResolverService.resolvePushUserKey(actor);
	 * 
	 * SanctionOrderMaster master =
	 * sanctionOrderMasterRepository.findBySanctionOrderNumber(sanctionOrderNumber)
	 * .orElseThrow(() -> new
	 * UnipayIntegrationException("Sanction order not found: " +
	 * sanctionOrderNumber));
	 * 
	 * List<SanctionOrderMemberDetail> details =
	 * sanctionOrderMemberDetailRepository.findBySanctionOrderNumber(
	 * sanctionOrderNumber);
	 * 
	 * if (details == null || details.isEmpty()) { throw new
	 * UnipayIntegrationException("No beneficiary rows found for sanction order: " +
	 * sanctionOrderNumber); }
	 * 
	 * String existingPushStatus = safe(master.getPushStatus()); if
	 * ("SUCCESS".equalsIgnoreCase(existingPushStatus) ||
	 * "PUSHED".equalsIgnoreCase(existingPushStatus)) { response.setSuccess(true);
	 * response.setPushStatus(existingPushStatus);
	 * response.setMessage("Sanction order is already pushed to UniPay"); return
	 * response; }
	 * 
	 * String xmlPayload = buildSaveSanctionOrderXml(master, details); String token
	 * = unipayAuthService.getValidToken(userKey); String url =
	 * normalizeBaseUrl(uniPayProperties.getBaseUrl()) +
	 * "/api/Payments/Save_Sanction_Orders";
	 * 
	 * HttpHeaders headers = new HttpHeaders(); headers.setBearerAuth(token);
	 * headers.setContentType(MediaType.APPLICATION_XML);
	 * headers.setAccept(List.of(MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN,
	 * MediaType.ALL));
	 * 
	 * HttpEntity<String> requestEntity = new HttpEntity<>(xmlPayload, headers);
	 * 
	 * try { ResponseEntity<UnipayBaseResponse> apiResponse =
	 * unipayRestTemplate.exchange( url, HttpMethod.POST, requestEntity,
	 * UnipayBaseResponse.class );
	 * 
	 * UnipayBaseResponse body = apiResponse.getBody(); String responseJson = body
	 * != null ? objectMapper.writeValueAsString(body) : null;
	 * 
	 * if (body == null) { markPushFailed(master, xmlPayload,
	 * "Empty response received from UniPay", actor);
	 * saveApiLog(master.getSanctionOrderNumber(), null, "SAVE_SANCTION_ORDER",
	 * "POST", url, xmlPayload, null, null, "500", "FAILED", false,
	 * "Empty response received from UniPay", actor); throw new
	 * UnipayIntegrationException("Empty response received from UniPay"); }
	 * 
	 * if (Boolean.TRUE.equals(body.getIsSuccess())) {
	 * master.setRequestXml(xmlPayload); master.setPushStatus("SUCCESS");
	 * master.setUnipayMessage(body.getMessage());
	 * master.setResponseJson(responseJson);
	 * master.setPushedAt(LocalDateTime.now());
	 * master.setModifiedAt(LocalDateTime.now());
	 * master.setModifiedBy(defaultString(actor, "SYSTEM"));
	 * sanctionOrderMasterRepository.save(master);
	 * 
	 * saveApiLog(master.getSanctionOrderNumber(), null, "SAVE_SANCTION_ORDER",
	 * "POST", url, xmlPayload, null, responseJson, "200", "SUCCESS", true,
	 * body.getMessage(), actor);
	 * 
	 * response.setSuccess(true); response.setPushStatus("SUCCESS");
	 * response.setMessage(body.getMessage());
	 * response.setUnipayResponse(responseJson); return response; }
	 * 
	 * markPushFailed(master, xmlPayload, safe(body.getMessage()), actor);
	 * 
	 * saveApiLog(master.getSanctionOrderNumber(), null, "SAVE_SANCTION_ORDER",
	 * "POST", url, xmlPayload, null, responseJson, "400", "FAILED", false,
	 * body.getMessage(), actor);
	 * 
	 * response.setSuccess(false); response.setPushStatus("FAILED");
	 * response.setMessage(body.getMessage());
	 * response.setUnipayResponse(responseJson); return response;
	 * 
	 * } catch (UnipayIntegrationException e) { throw e; } catch (Exception e) {
	 * markPushFailed(master, xmlPayload, e.getMessage(), actor);
	 * 
	 * saveApiLog(master.getSanctionOrderNumber(), null, "SAVE_SANCTION_ORDER",
	 * "POST", url, xmlPayload, null, null, "500", "FAILED", false, e.getMessage(),
	 * actor);
	 * 
	 * throw new
	 * UnipayIntegrationException("Failed to push sanction order to UniPay", e); } }
	 */
    @Override
    public UnipaySsoRedirectResponse buildUnipaySsoRedirectUrl(Long sanctionOrderNumber, String requestedBy) {
        String actor = unipayUserKeyResolverService.resolveAuditUsername(requestedBy);
        String signatoryUserKey = unipayUserKeyResolverService.resolveSignatoryUserKey(actor);

        UnipayTokenResult tokenResult = unipayAuthService.getTokenDetails(signatoryUserKey);
        String token = tokenResult.getToken();

        if (isBlank(token)) {
            throw new UnipayIntegrationException("Unable to generate UniPay SSO token");
        }

        String redirectUrl = normalizeSsoBaseUrl(uniPayProperties.getSsoBaseUrl())
                + "/SSOLogin.aspx?token="
                + URLEncoder.encode(token, StandardCharsets.UTF_8);

        saveApiLog(
                sanctionOrderNumber,
                null,
                "UNIPAY_SSO_REDIRECT",
                "GET",
                redirectUrl,
                null,
                null,
                "SSO URL generated successfully",
                "200",
                "SUCCESS",
                true,
                "SSO redirect URL generated",
                actor
        );

        UnipaySsoRedirectResponse response = new UnipaySsoRedirectResponse();
        response.setSuccess(true);
        response.setSanctionOrderNumber(sanctionOrderNumber);
        response.setRedirectUrl(redirectUrl);
        response.setTokenExpiresAt(tokenResult.getExpiresAt());
        response.setMessage("UniPay SSO redirect URL generated successfully");
        return response;
    }

    @Override
    @Transactional
    public UnipaySyncStatusResponse syncSanctionOrderStatusFromUnipay(Long sanctionOrderNumber, String syncedBy) {
        validateStatusConfig();

        String actor = unipayUserKeyResolverService.resolveAuditUsername(syncedBy);
        String userKey = unipayUserKeyResolverService.resolvePushUserKey(actor);

        SanctionOrderMaster master = sanctionOrderMasterRepository.findBySanctionOrderNumber(sanctionOrderNumber)
                .orElseThrow(() -> new UnipayIntegrationException("Sanction order not found: " + sanctionOrderNumber));

        List<SanctionOrderMemberDetail> detailRows =
                sanctionOrderMemberDetailRepository.findBySanctionOrderNumber(sanctionOrderNumber);

        if (detailRows == null || detailRows.isEmpty()) {
            throw new UnipayIntegrationException("No sanction order beneficiary rows found for: " + sanctionOrderNumber);
        }

        String token = unipayAuthService.getValidToken(userKey);

        List<UnipaySanctionStatusDto> statusList = fetchSanctionStatusInternal(sanctionOrderNumber, token, actor);
        List<UnipayBeneficiaryResponseDto> beneficiaryResponseList =
                fetchBeneficiaryResponseInternal(sanctionOrderNumber, token, actor);

        String sanctionStatus = statusList.isEmpty() ? "UNKNOWN" : safe(statusList.get(0).getStatus());
        int successCount = 0;
        int failedCount = 0;

        for (UnipayBeneficiaryResponseDto dto : beneficiaryResponseList) {
            SanctionOrderMemberDetail detail = sanctionOrderMemberDetailRepository
                    .findBySanctionOrderNumberAndPortalReferenceNo(sanctionOrderNumber, dto.getPortalReferenceNo())
                    .orElse(null);

            if (detail == null) {
                saveApiLog(
                        sanctionOrderNumber,
                        dto.getPortalReferenceNo(),
                        "SANCTION_ORDER_RESPONSE_SYNC",
                        "POST",
                        normalizeBaseUrl(uniPayProperties.getBaseUrl()) + "/api/Payments/Sanction_Order_Response",
                        null,
                        null,
                        null,
                        "404",
                        "FAILED",
                        false,
                        "Portal reference not found in local DB during sync",
                        actor
                );
                continue;
            }

            applyBeneficiarySync(detail, dto, actor);
            sanctionOrderMemberDetailRepository.save(detail);

            if (dto.getPaymentStatusId() != null && dto.getPaymentStatusId() == 120) {
                successCount++;
            } else if (dto.getPaymentStatusId() != null && dto.getPaymentStatusId() == 110) {
                failedCount++;
            }
        }

        master.setUnipayMessage(sanctionStatus);
        master.setResponseJson(buildCombinedSyncResponseJson(statusList, beneficiaryResponseList));
        master.setModifiedAt(LocalDateTime.now());
        master.setModifiedBy(defaultString(actor, "SYSTEM"));
        tryInvoke(master, "setLastStatusSyncAt", LocalDateTime.class, LocalDateTime.now());
        tryInvoke(master, "setPaymentStatus", String.class, sanctionStatus);

        sanctionOrderMasterRepository.save(master);

        UnipaySyncStatusResponse result = new UnipaySyncStatusResponse();
        result.setSuccess(true);
        result.setSanctionOrderNumber(sanctionOrderNumber);
        result.setSanctionStatus(sanctionStatus);
        result.setTotalBeneficiaries(beneficiaryResponseList.size());
        result.setSuccessCount(successCount);
        result.setFailedCount(failedCount);
        result.setRawStatusResponse(objectToJson(statusList));
        result.setRawBeneficiaryResponse(objectToJson(beneficiaryResponseList));
        result.setMessage("UniPay status synced successfully");
        return result;
    }

    @Override
    public List<UnipayBeneficiaryResponseDto> getUnipayBeneficiaryResponse(Long sanctionOrderNumber, String requestedBy) {
        validateStatusConfig();
        String actor = unipayUserKeyResolverService.resolveAuditUsername(requestedBy);
        String userKey = unipayUserKeyResolverService.resolvePushUserKey(actor);
        String token = unipayAuthService.getValidToken(userKey);
        return fetchBeneficiaryResponseInternal(sanctionOrderNumber, token, actor);
    }

    private List<UnipaySanctionStatusDto> fetchSanctionStatusInternal(Long sanctionOrderNumber, String token, String requestedBy) {
        String url = normalizeBaseUrl(uniPayProperties.getBaseUrl()) + "/api/Payments/Sanction_Order_Status";

        Map<String, String> requestBody = Map.of(
                "PortalID", defaultString(uniPayProperties.getPortalId(), ""),
                "SanctionOrderID", String.valueOf(sanctionOrderNumber)
        );

        String requestJson = objectToJson(requestBody);

        try {
            HttpHeaders headers = buildJsonBearerHeaders(token);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<UnipayBaseResponse> response = unipayRestTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    UnipayBaseResponse.class
            );

            UnipayBaseResponse body = response.getBody();
            if (body == null) {
                throw new UnipayIntegrationException("Empty response from Sanction_Order_Status");
            }

            String responseJson = objectToJson(body);
            saveApiLog(
                    sanctionOrderNumber,
                    null,
                    "SANCTION_ORDER_STATUS",
                    "POST",
                    url,
                    requestJson,
                    null,
                    responseJson,
                    String.valueOf(response.getStatusCode().value()),
                    Boolean.TRUE.equals(body.getIsSuccess()) ? "SUCCESS" : "FAILED",
                    Boolean.TRUE.equals(body.getIsSuccess()),
                    body.getMessage(),
                    requestedBy
            );

            if (!Boolean.TRUE.equals(body.getIsSuccess())) {
                throw new UnipayIntegrationException("Failed to fetch sanction status: " + safe(body.getMessage()));
            }

            return parseEmbeddedResponseValueList(body.getResponseValue(),
                    new TypeReference<List<UnipaySanctionStatusDto>>() {},
                    UnipaySanctionStatusDto.class);

        } catch (UnipayIntegrationException e) {
            throw e;
        } catch (Exception e) {
            saveApiLog(
                    sanctionOrderNumber,
                    null,
                    "SANCTION_ORDER_STATUS",
                    "POST",
                    url,
                    requestJson,
                    null,
                    null,
                    "500",
                    "FAILED",
                    false,
                    e.getMessage(),
                    requestedBy
            );
            throw new UnipayIntegrationException("Failed to fetch sanction order status from UniPay", e);
        }
    }

    private List<UnipayBeneficiaryResponseDto> fetchBeneficiaryResponseInternal(Long sanctionOrderNumber, String token, String requestedBy) {
        String url = normalizeBaseUrl(uniPayProperties.getBaseUrl()) + "/api/Payments/Sanction_Order_Response";

        Map<String, String> requestBody = Map.of(
                "PortalID", defaultString(uniPayProperties.getPortalId(), ""),
                "SanctionOrderID", String.valueOf(sanctionOrderNumber)
        );

        String requestJson = objectToJson(requestBody);

        try {
            HttpHeaders headers = buildJsonBearerHeaders(token);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<UnipayBaseResponse> response = unipayRestTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    UnipayBaseResponse.class
            );

            UnipayBaseResponse body = response.getBody();
            if (body == null) {
                throw new UnipayIntegrationException("Empty response from Sanction_Order_Response");
            }

            String responseJson = objectToJson(body);

            saveApiLog(
                    sanctionOrderNumber,
                    null,
                    "SANCTION_ORDER_RESPONSE",
                    "POST",
                    url,
                    requestJson,
                    null,
                    responseJson,
                    String.valueOf(response.getStatusCode().value()),
                    Boolean.TRUE.equals(body.getIsSuccess()) ? "SUCCESS" : "FAILED",
                    Boolean.TRUE.equals(body.getIsSuccess()),
                    body.getMessage(),
                    requestedBy
            );

            if (!Boolean.TRUE.equals(body.getIsSuccess())) {
                throw new UnipayIntegrationException("Failed to fetch beneficiary response: " + safe(body.getMessage()));
            }

            return parseEmbeddedResponseValueList(
                    body.getResponseValue(),
                    new TypeReference<List<UnipayBeneficiaryResponseDto>>() {},
                    UnipayBeneficiaryResponseDto.class
            );

        } catch (UnipayIntegrationException e) {
            throw e;
        } catch (Exception e) {
            saveApiLog(
                    sanctionOrderNumber,
                    null,
                    "SANCTION_ORDER_RESPONSE",
                    "POST",
                    url,
                    requestJson,
                    null,
                    null,
                    "500",
                    "FAILED",
                    false,
                    e.getMessage(),
                    requestedBy
            );
            throw new UnipayIntegrationException("Failed to fetch sanction order beneficiary response from UniPay", e);
        }
    }

    private void applyBeneficiarySync(SanctionOrderMemberDetail detail,
                                      UnipayBeneficiaryResponseDto dto,
                                      String syncedBy) {

        tryInvoke(detail, "setUnipayReferenceNo", String.class, dto.getUniPayReferenceNo());
        tryInvoke(detail, "setBankTransactionNo", String.class, dto.getBankTransactionNo());
        tryInvoke(detail, "setPaymentStatusId", Integer.class, dto.getPaymentStatusId());
        tryInvoke(detail, "setIsPaymentFailed", Boolean.class, dto.getIsPaymentFailed() != null && dto.getIsPaymentFailed() == 1);
        tryInvoke(detail, "setFailureReason", String.class, dto.getFailureReason());
        tryInvoke(detail, "setResponseDate", String.class, dto.getResponseDate());
        tryInvoke(detail, "setLastSyncAt", LocalDateTime.class, LocalDateTime.now());
        tryInvoke(detail, "setModifiedBy", String.class, defaultString(syncedBy, "SYSTEM"));
        tryInvoke(detail, "setModifiedAt", LocalDateTime.class, LocalDateTime.now());
    }

    private HttpHeaders buildJsonBearerHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON, MediaType.TEXT_PLAIN, MediaType.ALL));
        return headers;
    }

    private void validateStatusConfig() {
        if (isBlank(uniPayProperties.getBaseUrl())) {
            throw new UnipayIntegrationException("unipay.baseUrl is missing");
        }
        if (isBlank(uniPayProperties.getSsoBaseUrl())) {
            throw new UnipayIntegrationException("unipay.ssoBaseUrl is missing");
        }
        if (isBlank(uniPayProperties.getPortalId())) {
            throw new UnipayIntegrationException("unipay.portalId is missing");
        }
    }

    private void validatePushConfig() {
        if (isBlank(uniPayProperties.getBaseUrl())) {
            throw new UnipayIntegrationException("unipay.baseUrl is missing");
        }
        if (isBlank(uniPayProperties.getPortalId())) {
            throw new UnipayIntegrationException("unipay.portalId is missing");
        }
        if (isBlank(uniPayProperties.getSchemeId())) {
            throw new UnipayIntegrationException("unipay.schemeId is missing");
        }
        resolveConfiguredSchemeId();
    }

    private void markPushFailed(SanctionOrderMaster master, String xmlPayload, String message, String pushedBy) {
        master.setRequestXml(xmlPayload);
        master.setPlainRequestXml(xmlPayload);
        master.setPushStatus("FAILED");
        master.setUnipayMessage(message);
        master.setModifiedAt(LocalDateTime.now());
        master.setModifiedBy(defaultString(pushedBy, "SYSTEM"));
        sanctionOrderMasterRepository.save(master);
    }

    private String buildSaveSanctionOrderXml(SanctionOrderMaster master, List<SanctionOrderMemberDetail> details) {
        StringBuilder sb = new StringBuilder();
        sb.append("<ROOT Descriptions=\"Aajiveekamart Disbursement\">");

        String sanctionDate = LocalDate.now().format(UNIPAY_DATE_FORMAT);
        Long schemeId = resolveConfiguredSchemeId();
        String categoryId = defaultString(master.getCategoryId(), DEFAULT_CATEGORY_ID);
        String subCategoryId = defaultString(master.getSubCategoryId(), DEFAULT_SUB_CATEGORY_ID);
        Integer year = LocalDate.now().getYear();

        for (SanctionOrderMemberDetail d : details) {
            validateDetailBeforePush(master, d);

            Integer paymentMode = resolvePaymentMode(master, d);
            Long demographyId = resolveDemographyId(d.getPsmId());

            sb.append("<ROWS ")
              .append("Portal_ID=\"").append(xml(uniPayProperties.getPortalId())).append("\" ")
              .append("Sanction_Order_ID=\"").append(master.getSanctionOrderNumber()).append("\" ")
              .append("Portal_ReferenceNo=\"").append(xml(defaultString(d.getPortalReferenceNo(), ""))).append("\" ")
              .append("Status_ID=\"20\" ")
              .append("Scheme_ID=\"").append(schemeId).append("\" ")
              .append("Category_ID=\"").append(xml(categoryId)).append("\" ")
              .append("Sub_Category_ID=\"").append(xml(subCategoryId)).append("\" ")
              .append("Sanction_Date=\"").append(sanctionDate).append("\" ")
              .append("Payment_Receiver_Name_En=\"").append(xml(defaultString(d.getShgMemberName(), ""))).append("\" ")
              .append("Credit_Account_No=\"").append(xml(defaultString(d.getAccountNumber(), ""))).append("\" ")
              .append("Credit_IFSC=\"").append(xml(defaultString(d.getIfscCode(), ""))).append("\" ")
              .append("Amount=\"").append(formatAmount(d.getIndividualAmount())).append("\" ")
              .append("Address=\"").append(xml(defaultString(d.getAddress(), ""))).append("\" ")
              .append("EmailID=\"").append(xml(defaultString(d.getEmailId(), ""))).append("\" ")
              .append("MobileNo=\"").append(xml(defaultString(d.getMobileNo(), ""))).append("\" ")
              .append("PaymentMode=\"").append(paymentMode).append("\" ")
              .append("Descriptions=\"").append(xml(defaultString(master.getRemarks(), DEFAULT_DESCRIPTION))).append("\" ");

            if (d.getDistrictId() != null && d.getDistrictId() > 0) {
                sb.append("District_ID=\"").append(d.getDistrictId()).append("\" ");
            }

            sb.append("Demography_ID=\"").append(demographyId).append("\" ")
              .append("SOType=\"").append(DEFAULT_SO_TYPE).append("\" ")
              .append("FrequencyValue=\"").append(DEFAULT_FREQUENCY_VALUE).append("\" ")
              .append("Year=\"").append(year).append("\" ");

            if (d.getBeneficiaryId() != null && !d.getBeneficiaryId().trim().isEmpty()) {
                sb.append("Beneficiary_ID=\"").append(xml(d.getBeneficiaryId())).append("\" ");
            }

            sb.append("/>");

            log.info(
                "UniPay XML Row | SO={} | PortalRef={} | SchemeId={} | PaymentMode={} | CategoryId={} | SubCategoryId={} | DemographyId={} | SOType={} | FrequencyValue={} | Year={} | Amount={} | IFSC={} | Account={}",
                master.getSanctionOrderNumber(),
                d.getPortalReferenceNo(),
                schemeId,
                paymentMode,
                categoryId,
                subCategoryId,
                demographyId,
                DEFAULT_SO_TYPE,
                DEFAULT_FREQUENCY_VALUE,
                year,
                d.getIndividualAmount(),
                d.getIfscCode(),
                d.getAccountNumber()
            );
        }

        sb.append("</ROOT>");
        return sb.toString();
    }
    private Integer resolvePaymentMode(SanctionOrderMaster master, SanctionOrderMemberDetail detail) {
        return DEFAULT_PAYMENT_MODE;
    }

    private void validateDetailBeforePush(SanctionOrderMaster master, SanctionOrderMemberDetail d) {
        if (isBlank(d.getPortalReferenceNo())) {
            throw new UnipayIntegrationException("Portal reference number missing for one or more beneficiaries");
        }
        if (isBlank(d.getShgMemberName())) {
            throw new UnipayIntegrationException("Beneficiary name missing for portal reference: " + d.getPortalReferenceNo());
        }
        if (isBlank(d.getAccountNumber())) {
            throw new UnipayIntegrationException("Account number missing for portal reference: " + d.getPortalReferenceNo());
        }
        if (isBlank(d.getIfscCode())) {
            throw new UnipayIntegrationException("IFSC missing for portal reference: " + d.getPortalReferenceNo());
        }
        if (d.getIndividualAmount() == null || d.getIndividualAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new UnipayIntegrationException("Invalid amount for portal reference: " + d.getPortalReferenceNo());
        }
    }
    
    private void normalizeUnipayFields(SanctionOrderMaster master, List<SanctionOrderMemberDetail> details) {
        Long schemeId = resolveConfiguredSchemeId();
        Integer year = LocalDate.now().getYear();

        master.setSchemeId(schemeId);
        master.setPaymentMode(DEFAULT_PAYMENT_MODE);
        master.setSoType(DEFAULT_SO_TYPE);
        master.setFrequencyValue(DEFAULT_FREQUENCY_VALUE);
        master.setPaymentYear(year);
        master.setCategoryId(defaultString(master.getCategoryId(), DEFAULT_CATEGORY_ID));
        master.setSubCategoryId(defaultString(master.getSubCategoryId(), DEFAULT_SUB_CATEGORY_ID));
        master.setRemarks(defaultString(master.getRemarks(), DEFAULT_DESCRIPTION));

        for (SanctionOrderMemberDetail detail : details) {
            detail.setSchemeId(schemeId);
            detail.setPaymentMode(DEFAULT_PAYMENT_MODE);
            detail.setSoType(DEFAULT_SO_TYPE);
            detail.setFrequencyValue(DEFAULT_FREQUENCY_VALUE);
            detail.setPaymentYear(year);
            detail.setPsmId(resolveDemographyId(detail.getPsmId()));
        }
    }

    private Long resolveConfiguredSchemeId() {
        try {
            Long schemeId = Long.valueOf(uniPayProperties.getSchemeId());
            if (schemeId <= 0) {
                throw new IllegalArgumentException("unipay.schemeId must be greater than 0");
            }
            return schemeId;
        } catch (Exception e) {
            throw new UnipayIntegrationException("Invalid unipay.schemeId configured: " + uniPayProperties.getSchemeId(), e);
        }
    }

    private Long resolveDemographyId(Long psmId) {
        return (psmId != null && psmId > 0) ? psmId : DEFAULT_DEMOGRAPHY_ID;
    }
    
    private String formatAmount(BigDecimal amount) {
        return amount.setScale(2, BigDecimal.ROUND_HALF_UP).toPlainString();
    }

    private String normalizeBaseUrl(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private String normalizeSsoBaseUrl(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private String objectToJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return null;
        }
    }

    private String buildCombinedSyncResponseJson(List<UnipaySanctionStatusDto> statusList,
                                                 List<UnipayBeneficiaryResponseDto> beneficiaryList) {
        try {
            return objectMapper.writeValueAsString(
                    Map.of(
                            "status", statusList == null ? Collections.emptyList() : statusList,
                            "beneficiaries", beneficiaryList == null ? Collections.emptyList() : beneficiaryList
                    )
            );
        } catch (Exception e) {
            return null;
        }
    }

    private <T> List<T> parseEmbeddedResponseValueList(String responseValue,
                                                       TypeReference<List<T>> listType,
                                                       Class<T> singleType) {
        try {
            String cleaned = unwrapEmbeddedJson(responseValue);
            if (isBlank(cleaned) || "null".equalsIgnoreCase(cleaned)) {
                return Collections.emptyList();
            }

            JsonNode node = objectMapper.readTree(cleaned);

            if (node.isArray()) {
                return objectMapper.convertValue(node, listType);
            }
            if (node.isObject()) {
                return List.of(objectMapper.treeToValue(node, singleType));
            }
            return Collections.emptyList();
        } catch (Exception e) {
            throw new UnipayIntegrationException("Unable to parse UniPay responseValue", e);
        }
    }

    private String unwrapEmbeddedJson(String value) {
        if (value == null) {
            return null;
        }

        String result = value.trim();

        if (result.startsWith("\"") && result.endsWith("\"") && result.length() >= 2) {
            try {
                result = objectMapper.readValue(result, String.class);
            } catch (Exception ignored) {
                result = result.substring(1, result.length() - 1);
            }
        }

        result = result.replace("\\\"", "\"");
        return result.trim();
    }

    private void tryInvoke(Object target, String methodName, Class<?> paramType, Object value) {
        try {
            Method method = target.getClass().getMethod(methodName, paramType);
            method.invoke(target, value);
            return;
        } catch (Exception ignored) {
        }

        try {
            if (paramType == Boolean.class) {
                Method method = target.getClass().getMethod(methodName, boolean.class);
                method.invoke(target, value != null && (Boolean) value);
                return;
            }
            if (paramType == Integer.class) {
                Method method = target.getClass().getMethod(methodName, int.class);
                method.invoke(target, value == null ? 0 : (Integer) value);
            }
        } catch (Exception ignored) {
        }
    }

    private String defaultString(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String xml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("\"", "&quot;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("'", "&apos;");
    }

    private void saveApiLog(Long sanctionOrderNumber,
                            String portalReferenceNo,
                            String apiName,
                            String httpMethod,
                            String endpoint,
                            String requestPayload,
                            String encryptedRequestPayload,
                            String responsePayload,
                            String responseCode,
                            String apiStatus,
                            Boolean isSuccess,
                            String remarks,
                            String createdBy) {
        try {
            UnipayApiLog logEntity = new UnipayApiLog();
            logEntity.setSanctionOrderNumber(sanctionOrderNumber);
            logEntity.setPortalReferenceNo(portalReferenceNo);
            logEntity.setApiName(apiName);
            logEntity.setHttpMethod(httpMethod);
            logEntity.setEndpoint(endpoint);
            logEntity.setApiUrl(endpoint);
            logEntity.setRequestPayload(requestPayload);
            logEntity.setEncryptedRequestPayload(encryptedRequestPayload);
            logEntity.setResponsePayload(responsePayload);
            logEntity.setResponseCode(responseCode);
            logEntity.setApiStatus(apiStatus);
            logEntity.setIsSuccess(isSuccess);
            logEntity.setRemarks(remarks);
            logEntity.setCreatedBy(defaultString(createdBy, "SYSTEM"));
            unipayApiLogRepository.save(logEntity);
        } catch (Exception ex) {
            log.warn("Unable to save UniPay API log: {}", ex.getMessage());
        }
    }
}
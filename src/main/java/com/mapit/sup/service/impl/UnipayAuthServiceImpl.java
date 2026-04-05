package com.mapit.sup.service.impl;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mapit.sup.trade.config.UniPayProperties;
import com.mapit.sup.trade.dto.UnipayAuthRequest;
import com.mapit.sup.trade.dto.UnipayBaseResponse;
import com.mapit.sup.trade.dto.UnipayTokenResult;
import com.mapit.sup.trade.entity.UnipayApiLog;
import com.mapit.sup.trade.exception.UnipayIntegrationException;
import com.mapit.sup.trade.repository.UnipayApiLogRepository;
import com.mapit.sup.trade.service.UnipayAuthService;

@Service
public class UnipayAuthServiceImpl implements UnipayAuthService {

	private static final Logger log = LoggerFactory.getLogger(UnipayAuthServiceImpl.class);

	private final RestTemplate unipayRestTemplate;
	private final UniPayProperties uniPayProperties;
	private final ObjectMapper objectMapper;
	private final UnipayApiLogRepository unipayApiLogRepository;

	private final Map<String, TokenCacheEntry> tokenCache = new ConcurrentHashMap<>();

	public UnipayAuthServiceImpl(@Qualifier("unipayRestTemplate") RestTemplate unipayRestTemplate,
			UniPayProperties uniPayProperties, ObjectMapper objectMapper,
			UnipayApiLogRepository unipayApiLogRepository) {
		this.unipayRestTemplate = unipayRestTemplate;
		this.uniPayProperties = uniPayProperties;
		this.objectMapper = objectMapper;
		this.unipayApiLogRepository = unipayApiLogRepository;
	}

	@Override
	public String getValidToken(String userKey) {
		validateRequiredConfig(userKey);

		TokenCacheEntry cached = tokenCache.get(userKey);
		if (isTokenUsable(cached)) {
			return cached.token;
		}

		synchronized (getLockKey(userKey).intern()) {
			cached = tokenCache.get(userKey);
			if (isTokenUsable(cached)) {
				return cached.token;
			}
			return refreshToken(userKey);
		}
	}

	@Override
	public String refreshToken(String userKey) {
		if (Boolean.FALSE.equals(uniPayProperties.getEnabled())) {
			throw new UnipayIntegrationException("Unipay disbursement integration is disabled");
		}

		validateRequiredConfig(userKey);

		String url = normalizeUrl(uniPayProperties.getBaseUrl()) + "/api/auth";

		UnipayAuthRequest requestBody = new UnipayAuthRequest(
				uniPayProperties.getPortalKey(),
				uniPayProperties.getSecretKey(),
				userKey
		);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.setAccept(List.of(MediaType.APPLICATION_JSON));

		HttpEntity<UnipayAuthRequest> requestEntity = new HttpEntity<>(requestBody, headers);
		String safeRequestJson = buildSafeAuthRequestJson(userKey);

		try {
			ResponseEntity<UnipayBaseResponse> response = unipayRestTemplate.exchange(
					url,
					HttpMethod.POST,
					requestEntity,
					UnipayBaseResponse.class
			);

			UnipayBaseResponse body = response.getBody();

			if (body == null) {
				saveApiLog("AUTH", url, safeRequestJson, null, "FAILED", "Empty response from UniPay auth");
				throw new UnipayIntegrationException("Empty response received from UniPay auth");
			}

			String responseJson = objectMapper.writeValueAsString(body);

			if (!Boolean.TRUE.equals(body.getIsSuccess())) {
				saveApiLog("AUTH", url, safeRequestJson, responseJson, "FAILED", body.getMessage());
				throw new UnipayIntegrationException("UniPay auth failed: " + nullSafe(body.getMessage()));
			}

			String token = sanitizeToken(body.getResponseValue());

			if (token == null || token.isBlank()) {
				saveApiLog("AUTH", url, safeRequestJson, responseJson, "FAILED", "Token missing in auth response");
				throw new UnipayIntegrationException("Token missing in UniPay auth response");
			}

			LocalDateTime expiry = extractExpiryFromJwt(token);
			if (expiry == null) {
				expiry = LocalDateTime.now().plusMinutes(4);
			}

			tokenCache.put(userKey, new TokenCacheEntry(token, expiry));

			saveApiLog("AUTH", url, safeRequestJson, responseJson, "SUCCESS", body.getMessage());
			log.info("UniPay auth token generated successfully for userKey={} expiresAt={}", mask(userKey), expiry);

			return token;

		} catch (UnipayIntegrationException e) {
			throw e;
		} catch (Exception e) {
			saveApiLog("AUTH", url, safeRequestJson, null, "FAILED", e.getMessage());
			throw new UnipayIntegrationException("Failed to authenticate with UniPay", e);
		}
	}

	@Override
	public UnipayTokenResult getTokenDetails(String userKey) {
		String token = getValidToken(userKey);
		TokenCacheEntry cacheEntry = tokenCache.get(userKey);
		return new UnipayTokenResult(token, cacheEntry != null ? cacheEntry.expiresAt : null,
				"UniPay token fetched successfully");
	}

	private boolean isTokenUsable(TokenCacheEntry entry) {
		if (entry == null || isBlank(entry.token) || entry.expiresAt == null) {
			return false;
		}
		return LocalDateTime.now().isBefore(entry.expiresAt.minusSeconds(30));
	}

	private void validateRequiredConfig(String userKey) {
		if (isBlank(uniPayProperties.getBaseUrl())) {
			throw new UnipayIntegrationException("unipay.baseUrl is missing");
		}
		if (isBlank(uniPayProperties.getPortalKey())) {
			throw new UnipayIntegrationException("unipay.portalKey is missing");
		}
		if (isBlank(uniPayProperties.getSecretKey())) {
			throw new UnipayIntegrationException("unipay.secretKey is missing");
		}
		if (isBlank(userKey)) {
			throw new UnipayIntegrationException("UniPay user key is missing");
		}
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private String sanitizeToken(String tokenValue) {
		if (tokenValue == null) {
			return null;
		}

		String token = tokenValue.trim();

		if (token.startsWith("\"") && token.endsWith("\"") && token.length() >= 2) {
			token = token.substring(1, token.length() - 1);
		}

		token = token.replace("\\\"", "\"").trim();
		return token;
	}

	private LocalDateTime extractExpiryFromJwt(String jwt) {
		try {
			String[] parts = jwt.split("\\.");
			if (parts.length < 2) {
				return null;
			}

			byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
			String payloadJson = new String(payloadBytes, StandardCharsets.UTF_8);
			JsonNode payload = objectMapper.readTree(payloadJson);

			if (!payload.has("exp")) {
				return null;
			}

			long exp = payload.get("exp").asLong();
			return LocalDateTime.ofInstant(Instant.ofEpochSecond(exp), ZoneId.systemDefault());
		} catch (Exception e) {
			return null;
		}
	}

	private String normalizeUrl(String url) {
		if (url == null || url.isBlank()) {
			throw new UnipayIntegrationException("UniPay base URL is not configured");
		}
		return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
	}

	private String buildSafeAuthRequestJson(String userKey) {
		return "{"
				+ "\"PortalKey\":\"" + mask(uniPayProperties.getPortalKey()) + "\","
				+ "\"SecurityKey\":\"" + mask(uniPayProperties.getSecretKey()) + "\","
				+ "\"UserKey\":\"" + mask(userKey) + "\""
				+ "}";
	}

	private String mask(String value) {
		if (value == null || value.length() < 8) {
			return "****";
		}
		return value.substring(0, 4) + "****" + value.substring(value.length() - 4);
	}

	private String nullSafe(String value) {
		return value == null ? "" : value;
	}

	private String getLockKey(String userKey) {
		return "UNIPAY_AUTH_" + userKey;
	}

	private void saveApiLog(String apiName, String url, String requestPayload, String responsePayload, String status,
			String message) {
		try {
			UnipayApiLog logEntity = new UnipayApiLog();
			logEntity.setApiName(apiName);
			logEntity.setHttpMethod("POST");
			logEntity.setEndpoint(url);
			logEntity.setApiUrl(url);
			logEntity.setRequestPayload(requestPayload);
			logEntity.setResponsePayload(responsePayload);
			logEntity.setApiStatus(status);
			logEntity.setIsSuccess("SUCCESS".equalsIgnoreCase(status));
			logEntity.setResponseCode("SUCCESS".equalsIgnoreCase(status) ? "200" : "500");
			logEntity.setRemarks(message);
			logEntity.setCreatedBy("SYSTEM");
			unipayApiLogRepository.save(logEntity);
		} catch (Exception ex) {
			log.warn("Unable to save UniPay API log: {}", ex.getMessage());
		}
	}

	private static class TokenCacheEntry {
		private final String token;
		private final LocalDateTime expiresAt;

		private TokenCacheEntry(String token, LocalDateTime expiresAt) {
			this.token = token;
			this.expiresAt = expiresAt;
		}
	}
}
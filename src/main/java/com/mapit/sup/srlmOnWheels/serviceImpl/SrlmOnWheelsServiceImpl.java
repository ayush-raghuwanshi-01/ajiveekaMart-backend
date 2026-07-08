package com.mapit.sup.srlmOnWheels.serviceImpl;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.mapit.sup.bean.ResponseObject;
import com.mapit.sup.bean.ServiceProviderRequestBean;
import com.mapit.sup.bean.UserBean;
import com.mapit.sup.constants.Constants;
import com.mapit.sup.dto.ShgDetailsResponseDto;
import com.mapit.sup.dto.VerifyShgResponseDto;
import com.mapit.sup.entity.SrlmShgMember;
import com.mapit.sup.entity.Users;
import com.mapit.sup.repository.SrlmShgMemberRepository;
import com.mapit.sup.repository.UserRepository;
import com.mapit.sup.service.CommonService;
import com.mapit.sup.service.UserService;
import com.mapit.sup.srlmOnWheels.constants.AssignmentStatus;
import com.mapit.sup.srlmOnWheels.dto.AssignmentActionResponseDTO;
import com.mapit.sup.srlmOnWheels.dto.CancelServiceRequestDTO;
import com.mapit.sup.srlmOnWheels.dto.ChangePasswordRequest;
import com.mapit.sup.srlmOnWheels.dto.ChangePasswordResponse;
import com.mapit.sup.srlmOnWheels.dto.CreateServiceRequestDTO;
import com.mapit.sup.srlmOnWheels.dto.CustomerServicesListDTO;
import com.mapit.sup.srlmOnWheels.dto.ProviderRatingResponseDTO;
import com.mapit.sup.srlmOnWheels.dto.ReviewDTO;
import com.mapit.sup.srlmOnWheels.dto.SamagraDetailsDto;
import com.mapit.sup.srlmOnWheels.dto.ServiceFeedbackDTO;
import com.mapit.sup.srlmOnWheels.dto.ServiceMappingDto;
import com.mapit.sup.srlmOnWheels.dto.ServiceProviderAssignmentResponseDTO;
import com.mapit.sup.srlmOnWheels.dto.ServiceProviderDTO;
import com.mapit.sup.srlmOnWheels.dto.ServiceProviderProfileUpdateRequest;
import com.mapit.sup.srlmOnWheels.dto.ServiceRequestAssignmentDto;
import com.mapit.sup.srlmOnWheels.dto.ServiceUpdateDto;
import com.mapit.sup.srlmOnWheels.entity.ServiceFeedback;
import com.mapit.sup.srlmOnWheels.entity.ServiceMaster;
import com.mapit.sup.srlmOnWheels.entity.ServiceProvider;
import com.mapit.sup.srlmOnWheels.entity.ServiceProviderSamagra;
import com.mapit.sup.srlmOnWheels.entity.ServiceProviderServices;
import com.mapit.sup.srlmOnWheels.entity.ServiceRequest;
import com.mapit.sup.srlmOnWheels.entity.ServiceRequestAssignment;
import com.mapit.sup.srlmOnWheels.repository.ServiceFeedbackRepository;
import com.mapit.sup.srlmOnWheels.repository.ServiceMasterRepository;
import com.mapit.sup.srlmOnWheels.repository.ServiceProviderRepository;
import com.mapit.sup.srlmOnWheels.repository.ServiceProviderSamagraRepository;
import com.mapit.sup.srlmOnWheels.repository.ServiceProviderServicesRepository;
import com.mapit.sup.srlmOnWheels.repository.ServiceRequestAssignmentRepository;
import com.mapit.sup.srlmOnWheels.repository.ServiceRequestRepository;
import com.mapit.sup.srlmOnWheels.service.SrlmOnWheelsService;
import com.mapit.sup.trade.entity.Customer;
import com.mapit.sup.trade.entity.FinancialYear;
import com.mapit.sup.trade.enums.WhatsappEvent;
import com.mapit.sup.trade.exception.BadRequestException;
import com.mapit.sup.trade.repository.CustomerRepository;
import com.mapit.sup.trade.repository.FinancialYearRepository;
import com.mapit.sup.trade.service.SendWhatsappMessageNotifications;
import com.mapit.sup.trade.service.UserPasswordHistoryService;
import com.mapit.sup.util.SUPUtil;
@Service
public class SrlmOnWheelsServiceImpl implements SrlmOnWheelsService {

    @Autowired
    SrlmShgMemberRepository srlmShgMemberRepository;

    @Autowired
    ServiceProviderRepository serviceProviderRepository;

    @Autowired
    UserService userService;

    @Autowired
    FinancialYearRepository financialYearRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    UserPasswordHistoryService userPasswordHistoryService;

    @Autowired
    private SendWhatsappMessageNotifications sendWhatsappMessageNotifications;
    
    @Value("${service.document.base-dir}")
    private String serviceDocumentBaseDir;
    
    @Autowired
    private ServiceMasterRepository serviceMasterRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private ServiceRequestRepository serviceRequestRepository;

    @Autowired
    private ServiceRequestAssignmentRepository serviceRequestAssignmentRepository;
    
    
    @Autowired
    private CommonService commonService;
    
    
    @Autowired
    private ServiceFeedbackRepository serviceFeedbackRepository;

    public static final Logger logger = LoggerFactory.getLogger(SrlmOnWheelsServiceImpl.class);


@Autowired
private ServiceProviderSamagraRepository samagraRepository;

@Autowired
private ServiceProviderServicesRepository serviceRepository;

    
@Transactional(rollbackFor = Exception.class)
@Override
public ResponseObject registerServiceProvider(
        ServiceProviderRequestBean bean,  List<MultipartFile> files) {

    ResponseObject responseObject = new ResponseObject();

    try {

        // =========================================================
        // VALIDATION
        // =========================================================

        if (bean.getSamagraDetails() == null) {
            return fail(responseObject,
                    "Samagra details required");
        }

        String samagraId =
                bean.getSamagraDetails().getSamagraId();

        if (samagraId == null
                || samagraId.trim().isEmpty()) {

            return fail(responseObject,
                    "Samagra ID required");
        }

        if (bean.getMobileNo() == null
                || bean.getMobileNo().trim().isEmpty()) {

            return fail(responseObject,
                    "Mobile number required");
        }

        // =========================================================
        // FIND EXISTING DATA
        // =========================================================

        ServiceProviderSamagra existingSamagra =
                samagraRepository.findBySamagraId(samagraId);

        ServiceProvider existingMobileProvider =
                serviceProviderRepository.findByMobileNo(
                        bean.getMobileNo());

        // =========================================================
        // MOBILE VALIDATION
        // =========================================================

        /*
         * CASE:
         * same mobile already used by another provider
         */

        if (existingMobileProvider != null) {


            if (existingSamagra == null
                    || !existingMobileProvider.getId().equals(
                    existingSamagra.getServiceProvider().getId())) {

                return fail(responseObject,
                        "Mobile number already registered");
            }
        }

        // =========================================================
        // EXISTING PROVIDER FLOW
        // =========================================================

        if (existingSamagra != null) {

            ServiceProvider existingProvider =
                    existingSamagra.getServiceProvider();

            if (existingProvider != null) {

                // =====================================================
                // APPROVED
                // =====================================================

                if ("APPROVED".equalsIgnoreCase(
                        existingProvider.getApprovalStatus())) {

                    return fail(responseObject,
                            "Provider already approved");
                }

                // =====================================================
                // PENDING
                // =====================================================

                if ("PENDING".equalsIgnoreCase(
                        existingProvider.getApprovalStatus())) {

                    return fail(responseObject,
                            "Request already pending");
                }

                // =====================================================
                // REJECTED -> UPDATE SAME ROW
                // =====================================================

                if ("REJECTED".equalsIgnoreCase(
                        existingProvider.getApprovalStatus())) {

                    // ================= UPDATE PROVIDER =================

                    existingProvider.setMobileNo(
                            bean.getMobileNo());

                    existingProvider.setBeneficiary(
                            bean.getBeneficiary());

                    existingProvider.setIsShg(
                            bean.getIsShg());

                    existingProvider.setShgMemberCode(
                            bean.getShgMemberCode());

                    existingProvider.setPincode(
                            bean.getPincode());

                    existingProvider.setPostOfficeName(
                            bean.getPostOfficeName());

                    existingProvider.setPresentStateId(
                            bean.getPresentStateId());

                    existingProvider.setPresentStateName(
                            bean.getPresentStateName());

                    existingProvider.setPresentDistrictId(
                            bean.getPresentDistrictId());

                    existingProvider.setPresentDistrictName(
                            bean.getPresentDistrictName());

                    existingProvider.setFullAddress(
                            bean.getFullAddress());

                    existingProvider.setApprovalStatus("PENDING");

                    existingProvider.setRejectRemark(null);

                    existingProvider.setIsApproved(false);

                    existingProvider.setIsAvailable(true);

                    existingProvider.setStatus("ACTIVE");

                    existingProvider.setIsMobileVerified(true);

                    existingProvider.setIsEmailVerified(false);

                    LocalDate td = LocalDate.now();

                    Date currentDate =
                            java.sql.Date.valueOf(td);

                    FinancialYear currentFy =
                            financialYearRepository.findByDate(
                                    currentDate);

                    existingProvider.setFinancialYear(
                            currentFy);

                    existingProvider =
                            serviceProviderRepository.save(
                                    existingProvider);

                    // ================= UPDATE SAMAGRA =================

                    SamagraDetailsDto samagraBean =
                            bean.getSamagraDetails();

                    existingSamagra.setSamagraId(
                            samagraBean.getSamagraId());

                    existingSamagra.setFirstName(
                            samagraBean.getFirstName());

                    existingSamagra.setMiddleName(
                            samagraBean.getMiddleName());

                    existingSamagra.setLastName(
                            samagraBean.getLastName());

                    existingSamagra.setGender(
                            samagraBean.getGender());

                    existingSamagra.setDob(
                            samagraBean.getDob());

                    existingSamagra.setEmailId(
                            samagraBean.getEmailId());

                    existingSamagra.setPermanentHomeAddress(
                            samagraBean.getPermanentHomeAddress());

                    existingSamagra.setPermanentDistrictName(
                            samagraBean.getPermanentDistrictName());

                    existingSamagra.setPermanentPincode(
                            samagraBean.getPermanentPincode());

                    existingSamagra.setPermanentStateName(
                            samagraBean.getPermanentStateName());

                    existingSamagra.setEducation(
                            samagraBean.getEducation());

                    existingSamagra.setIsResident(
                            samagraBean.getIsResident());

                    existingSamagra.setEkycStatus("PENDING");

                    samagraRepository.save(existingSamagra);

                    // =================================================
                    // DELETE OLD SERVICES
                    // =================================================

                    serviceRepository.deleteByServiceProvider_Id(
                            existingProvider.getId());

                    // =================================================
                    // SAVE NEW SERVICES
                    // =================================================

                    if (bean.getServices() != null
                            && !bean.getServices().isEmpty()) {
	
                    	for (int i = 0;
                    		     i < bean.getServices().size();
                    		     i++) {

                    		    ServiceMappingDto serviceBean =
                    		            bean.getServices().get(i);

                    		    ServiceProviderServices service =
                    		            new ServiceProviderServices();

                    		    service.setServiceProvider(existingProvider);

                    		    service.setServiceId(
                    		            serviceBean.getServiceId());

                    		    service.setCategoryId(
                    		            serviceBean.getCategoryId());

                    		    service.setSubcategoryId(
                    		            serviceBean.getSubcategoryId());

                    		    service.setServiceDescription(
                    		            serviceBean.getServiceDescription());

                    		    service.setServiceCost(
                    		            serviceBean.getServiceCost());

                    		    service.setGstPercent(
                    		            serviceBean.getGstPercent());

                    		    service.setSubscriptionAmount(
                    		            serviceBean.getSubscriptionAmount());

                    		    service.setApprovalStatus("PENDING");

                    		    service.setIsEnable(false);

                    		    service.setRating(0.0);

                    		    service.setTotalJobsCompleted(0);

                    		    service = serviceRepository.save(service);

                    		    // document upload
                    		    if (files != null
                    		            && files.size() > i
                    		            && files.get(i) != null
                    		            && !files.get(i).isEmpty()) {

                    		        MultipartFile file =
                    		                files.get(i);

                    		        Path dir = Paths.get(
                    		                serviceDocumentBaseDir,
                    		                String.valueOf(
                    		                        service.getId()));

                    		        Files.createDirectories(dir);

                    		        String originalName =
                    		                file.getOriginalFilename();

                    		        String ext = "";

                    		        if (originalName != null
                    		                && originalName.contains(".")) {

                    		            ext = originalName.substring(
                    		                    originalName.lastIndexOf("."));
                    		        }

                    		        String fileName =
                    		                "document" + ext;

                    		        Path target =
                    		                dir.resolve(fileName);

                    		        Files.copy(
                    		                file.getInputStream(),
                    		                target,
                    		                StandardCopyOption.REPLACE_EXISTING);

                    		        String documentUrl =
                    		                "/service-documents/"
                    		                        + service.getId()
                    		                        + "/"
                    		                        + fileName;

                    		        service.setDocumentPath(
                    		                documentUrl);

                    		        serviceRepository.save(service);
                    		    }
                    		}
                    }

                    responseObject.setStatus(true);

                    responseObject.setFlag(true);

                    responseObject.setMessage(
                            "Re-submitted successfully, waiting for approval");

                    return responseObject;
                }
            }
        }

        // =========================================================
        // NEW REGISTRATION FLOW
        // =========================================================

        UserBean userBean = new UserBean();

        userBean.setUsername(bean.getMobileNo());

        userBean.setPassword(bean.getPassword());

        userBean.setMobileNo(bean.getMobileNo());

        userBean.setName(
                bean.getSamagraDetails().getFirstName()
                + " "
                + bean.getSamagraDetails().getMiddleName()
                        + " "
                        + bean.getSamagraDetails().getLastName()
        );

        userBean.setStatus(Constants.STATUS_INACTIVE);

        Users user =
                userService.addServiceProvider(userBean);

        // =========================================================
        // CREATE PROVIDER
        // =========================================================

        ServiceProvider provider = new ServiceProvider();

        provider.setUserId(user.getId());

        provider.setMobileNo(bean.getMobileNo());

        provider.setBeneficiary(bean.getBeneficiary());

        provider.setIsShg(bean.getIsShg());

        provider.setShgMemberCode(bean.getShgMemberCode());

        provider.setPincode(bean.getPincode());

        provider.setPostOfficeName(bean.getPostOfficeName());

        provider.setPresentStateId(bean.getPresentStateId());

        provider.setPresentStateName(bean.getPresentStateName());

        provider.setPresentDistrictId(
                bean.getPresentDistrictId());

        provider.setPresentDistrictName(
                bean.getPresentDistrictName());

        provider.setFullAddress(bean.getFullAddress());

        provider.setStatus("ACTIVE");
        
        provider.setTotalJobsCompleted(0);

        provider.setIsMobileVerified(true);

        provider.setIsEmailVerified(false);

        provider.setIsAvailable(true);

        provider.setIsApproved(false);

        provider.setApprovalStatus("PENDING");

        provider.setRejectRemark(null);

        provider.setCreatedBy("SYSTEM");

        LocalDate td = LocalDate.now();

        Date currentDate =
                java.sql.Date.valueOf(td);

        FinancialYear currentFy =
                financialYearRepository.findByDate(
                        currentDate);

        provider.setFinancialYear(currentFy);

        provider =
                serviceProviderRepository.save(provider);

        // =========================================================
        // SAVE SAMAGRA
        // =========================================================

        SamagraDetailsDto samagraBean =
                bean.getSamagraDetails();

        ServiceProviderSamagra samagra =
                new ServiceProviderSamagra();

        samagra.setServiceProvider(provider);

        samagra.setSamagraId(
                samagraBean.getSamagraId());

        samagra.setFirstName(
                samagraBean.getFirstName());

        samagra.setMiddleName(
                samagraBean.getMiddleName());

        samagra.setLastName(
                samagraBean.getLastName());

        samagra.setGender(
                samagraBean.getGender());

        samagra.setDob(
                samagraBean.getDob());

        samagra.setEmailId(
                samagraBean.getEmailId());

        samagra.setPermanentHomeAddress(
                samagraBean.getPermanentHomeAddress());

        samagra.setPermanentDistrictName(
                samagraBean.getPermanentDistrictName());

        samagra.setPermanentPincode(
                samagraBean.getPermanentPincode());

        samagra.setPermanentStateName(
                samagraBean.getPermanentStateName());

        samagra.setEducation(
                samagraBean.getEducation());

        samagra.setIsResident(
                samagraBean.getIsResident());

        samagra.setEkycStatus("PENDING");

        samagraRepository.save(samagra);

        // =========================================================
        // SAVE SERVICES
        // =========================================================

        if (bean.getServices() != null
                && !bean.getServices().isEmpty()) {


        	for (int i = 0;
        		     i < bean.getServices().size();
        		     i++) {

        		    ServiceMappingDto serviceBean =
        		            bean.getServices().get(i);

        		    ServiceProviderServices service =
        		            new ServiceProviderServices();

        		    service.setServiceProvider(provider);

        		    service.setServiceId(
        		            serviceBean.getServiceId());

        		    service.setCategoryId(
        		            serviceBean.getCategoryId());

        		    service.setSubcategoryId(
        		            serviceBean.getSubcategoryId());

        		    service.setServiceDescription(
        		            serviceBean.getServiceDescription());

        		    service.setServiceCost(
        		            serviceBean.getServiceCost());

        		    service.setGstPercent(
        		            serviceBean.getGstPercent());

        		    service.setSubscriptionAmount(
        		            serviceBean.getSubscriptionAmount());

        		    service.setApprovalStatus("PENDING");

        		    service.setIsEnable(false);

        		    service.setRating(0.0);

        		    service.setTotalJobsCompleted(0);

        		    service = serviceRepository.save(service);

        		    // document upload
        		    if (files != null
        		            && files.size() > i
        		            && files.get(i) != null
        		            && !files.get(i).isEmpty()) {

        		        MultipartFile file =
        		                files.get(i);

        		        Path dir = Paths.get(
        		                serviceDocumentBaseDir,
        		                String.valueOf(
        		                        service.getId()));

        		        Files.createDirectories(dir);

        		        String originalName =
        		                file.getOriginalFilename();

        		        String ext = "";

        		        if (originalName != null
        		                && originalName.contains(".")) {

        		            ext = originalName.substring(
        		                    originalName.lastIndexOf("."));
        		        }

        		        String fileName =
        		                "document" + ext;

        		        Path target =
        		                dir.resolve(fileName);

        		        Files.copy(
        		                file.getInputStream(),
        		                target,
        		                StandardCopyOption.REPLACE_EXISTING);

        		        String documentUrl =
        		                "/service-documents/"
        		                        + service.getId()
        		                        + "/"
        		                        + fileName;

        		        service.setDocumentPath(
        		                documentUrl);

        		        serviceRepository.save(service);
        		    }
        		}
        }

        responseObject.setStatus(true);

        responseObject.setFlag(true);

        responseObject.setMessage(
                "Registration successful, waiting for approval");

    } catch (Exception e) {

        e.printStackTrace();

        return fail(responseObject,
                "Error while registering provider");
    }

    return responseObject;
}

private ResponseObject fail(ResponseObject res,
                            String msg) {

    res.setStatus(false);

    res.setMessage(msg);

    res.setFlag(false);

    return res;
}
    @Override
    public ChangePasswordResponse changePassword(ChangePasswordRequest request) {

        ChangePasswordResponse response = new ChangePasswordResponse();

        // Validate request
        if (request.getUserId() == null) {
            response.setStatus(false);
            response.setMessage("User ID is required");
            return response;
        }

        if (request.getOldPassword() == null || request.getNewPassword() == null) {
            response.setStatus(false);
            response.setMessage("Old and New passwords are required");
            return response;
        }

        if (request.getOldPassword().equals(request.getNewPassword())) {
            response.setStatus(false);
            response.setMessage("New password cannot be the same as the old password");
            return response;
        }

        Optional<Users> optionalUser = userRepository.findById(request.getUserId());

        if (optionalUser.isEmpty()) {
            response.setStatus(false);
            response.setMessage("User not found");
            return response;
        }

        Users user = optionalUser.get();

        try{

        // Initialize password encoder
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        // Validate old password
//        String encryptedOldPassword =
//                passwordEncoder.encode(request.getOldPassword());

            if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
                response.setStatus(false);
                response.setMessage("Old password is incorrect");
                return response;
            }

        // Encrypt and encode new password
            String encryptedPassword = passwordEncoder.encode(request.getNewPassword());

        // Update user details
            user.setPassword(encryptedPassword);
            user.setPasswordLastChanged(new Date());
            user.setForcePasswordChange("N");

        userRepository.save(user);

        // Save password history
        userPasswordHistoryService.savePassword(user.getId(), encryptedPassword);

        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        // Send WhatsApp notification
        logger.info(
                "sendWhatsappMessage CALLED | event={} | lang={} | mobile={} | vars={}",
                WhatsappEvent.PASSWORD_CHANGE_SUCCESSFUL,
                "en",
                user.getMobileNo(),
                Arrays.asList(user.getName())
        );

        sendWhatsappMessageNotifications.sendWhatsappMessage(
                WhatsappEvent.PASSWORD_CHANGE_SUCCESSFUL,
                "en",
                user.getMobileNo(),
                Arrays.asList(user.getName())
        );

        // Success response
        response.setStatus(true);
        response.setMessage("Password changed successfully");

        return response;
    }

    @Override
    public VerifyShgResponseDto verifyShg(String memberCode) {

        SrlmShgMember existing = srlmShgMemberRepository.findByShgMemberCode(memberCode);

        VerifyShgResponseDto res=new VerifyShgResponseDto();

        if(existing==null){
            res.setIsShgMember(false);
            res.setStatus(false);
            res.setMessage("User is not Shg Member .");
            res.setShgData(null);
            return res;
        }

        res.setIsShgMember(true);
        res.setStatus(true);
        res.setMessage("Shg member found with member code "+memberCode);

        ShgDetailsResponseDto dto= new ShgDetailsResponseDto();
        dto.setMemberName(existing.getMemberName());
        dto.setMemberCode(existing.getShgMemberCode());
        dto.setDob(existing.getDob());
        dto.setShgJoiningDate(existing.getShgJoiningDate());
        dto.setGender(existing.getGender());

        res.setShgData(dto);

    return res;
    }
    
    @Override
    public ResponseObject getAvailableServicesListForCustomer() {

        ResponseObject res = new ResponseObject();

        try {

            User loginUser = SUPUtil.getUserDetail();

            if (loginUser == null || loginUser.getUsername() == null) {
                throw new BadRequestException("User not logged in");
            }

            Users user = userRepository.findByUsername(loginUser.getUsername());

            if (user == null) {
                throw new BadRequestException("User not found");
            }

            List<Object[]> records =
                    serviceProviderRepository
                            .getAvailableServicesListForCustomer(user.getId());

            List<CustomerServicesListDTO> response = new ArrayList<>();

            for (Object[] row : records) {

            	CustomerServicesListDTO dto = new CustomerServicesListDTO();

            	dto.setServiceId(
            	        row[0] != null
            	                ? ((Number) row[0]).longValue()
            	                : null);

            	dto.setServiceName((String) row[1]);

            	dto.setCategoryId(
            	        row[2] != null
            	                ? ((Number) row[2]).longValue()
            	                : null);

            	dto.setCategoryName((String) row[3]);

            	dto.setSubCategoryId(
            	        row[4] != null
            	                ? ((Number) row[4]).longValue()
            	                : null);

            	dto.setSubCategoryName((String) row[5]);

            	dto.setDistrictId(
            	        row[6] != null
            	                ? ((Number) row[6]).longValue()
            	                : null);

            	dto.setDistrictName((String) row[7]);

            	dto.setProviderCount(
            	        row[8] != null
            	                ? ((Number) row[8]).longValue()
            	                : 0L);
                response.add(dto);
            }

            res.setStatus(true);
            res.setMessage("Services fetched successfully");
            res.setObject(response);

        }
        catch (BadRequestException e) {

            res.setStatus(false);
            res.setMessage(e.getMessage());

        }
        catch (Exception e) {

            e.printStackTrace();

            res.setStatus(false);
            res.setMessage("Something went wrong");
        }

        return res;
    }
    
//    @Override
//    public List<ServiceProviderDTO> getProviders(
//            Long serviceId,
//            String pincode) {
//
//        if (serviceId == null) {
//            throw new BadRequestException("Service ID required");
//        }
//
//        if (pincode == null || pincode.trim().isEmpty()) {
//            throw new BadRequestException("Pincode required");
//        }
//
//        if (!pincode.matches("\\d{6}")) {
//            throw new BadRequestException("Invalid pincode");
//        }
//
//        if (!serviceMasterRepository.existsById(serviceId)) {
//            throw new BadRequestException("Invalid service ID");
//        }
//
//        List<ServiceProviderServices> services =
//        		serviceRepository
//                        .getProvidersByService(serviceId, pincode);
//
//        if (services.isEmpty()) {
//            return Collections.emptyList();
//        }
//
//        List<ServiceProviderDTO> response = new ArrayList<>();
//
//        for (ServiceProviderServices sps : services) {
//
//            ServiceProvider sp = sps.getServiceProvider();
//
//            ServiceProviderSamagra samagra =
//            		samagraRepository
//                            .findByServiceProviderId(sp.getId())
//                            .orElse(null);
//
//            ServiceProviderDTO dto = new ServiceProviderDTO();
//
//            // ================= PROVIDER =================
//
//            dto.setId(sp.getId());
//            dto.setUserId(sp.getUserId());
//
//            dto.setMobileNo(sp.getMobileNo());
//            dto.setBeneficiary(sp.getBeneficiary());
//
//            dto.setGstinNo(sp.getGstinNo());
//
//            dto.setIsMobileVerified(
//                    sp.getIsMobileVerified());
//
//            dto.setIsEmailVerified(
//                    sp.getIsEmailVerified());
//
//            dto.setIsShg(
//                    sp.getIsShg());
//
//            dto.setIsAvailable(
//                    sp.getIsAvailable());
//
//            dto.setApprovalStatus(
//                    sp.getApprovalStatus());
//
//            dto.setRejectRemark(
//                    sp.getRejectRemark());
//
//            dto.setShgMemberCode(
//                    sp.getShgMemberCode());
//
//            dto.setTotalJobsCompleted(
//                    sp.getTotalJobsCompleted());
//
//            // ================= ADDRESS =================
//
//            dto.setPincode(sp.getPincode());
//            dto.setPostOfficeName(
//                    sp.getPostOfficeName());
//
//            dto.setPresentStateId(
//                    sp.getPresentStateId());
//
//            dto.setPresentStateName(
//                    sp.getPresentStateName());
//
//            dto.setPresentDistrictId(
//                    sp.getPresentDistrictId());
//
//            dto.setPresentDistrictName(
//                    sp.getPresentDistrictName());
//
//            dto.setFullAddress(
//                    sp.getFullAddress());
//
//            // ================= SERVICE =================
//
//            dto.setServiceId(
//                    sps.getServiceId());
//
//            dto.setServiceCost(
//                    sps.getServiceCost());
//
//            dto.setGstPercent(
//                    sps.getGstPercent());
//
//            dto.setServiceDescription(
//                    sps.getServiceDescription());
//
//            dto.setRating(
//                    sps.getRating());
//
//            dto.setTotalJobsCompleted(
//                    sps.getTotalJobsCompleted());
//
//            // ================= SERVICE NAME =================
//
//            ServiceMaster serviceMaster =
//                    serviceMasterRepository
//                            .findById(
//                                    sps.getServiceId())
//                            .orElse(null);
//
//            if (serviceMaster != null) {
//                dto.setServiceName(
//                        serviceMaster.getServiceName());
//            }
//
//            // ================= SAMAGRA =================
//
//            if (samagra != null) {
//
//                dto.setSamagraId(
//                        samagra.getSamagraId());
//
//                dto.setFirstName(
//                        samagra.getFirstName());
//
//                dto.setMiddleName(
//                        samagra.getMiddleName());
//
//                dto.setLastName(
//                        samagra.getLastName());
//
//                dto.setEmailId(
//                        samagra.getEmailId());
//
//                dto.setGender(
//                        samagra.getGender());
//
//                dto.setDob(
//                        samagra.getDob());
//
//                dto.setEducation(
//                        samagra.getEducation());
//
//                dto.setEkycStatus(
//                        samagra.getEkycStatus());
//
//                dto.setPermanentHomeAddress(
//                        samagra.getPermanentHomeAddress());
//
//                dto.setPermanentDistrictName(
//                        samagra.getPermanentDistrictName());
//
//                dto.setPermanentPincode(
//                        samagra.getPermanentPincode());
//
//                dto.setPermanentStateName(
//                        samagra.getPermanentStateName());
//            }
//
//            response.add(dto);
//        }
//
//        return response;
//    }
    @Override
    public List<ServiceProviderDTO> getProviders(Long serviceId) {

        if (serviceId == null) {
            throw new BadRequestException("Service ID required");
        }

        User loginUser = SUPUtil.getUserDetail();

        if (loginUser == null ||
                loginUser.getUsername() == null) {
            throw new BadRequestException("User not logged in");
        }

        Users user =
                userRepository.findByUsername(
                        loginUser.getUsername());

        if (user == null) {
            throw new BadRequestException("User not found");
        }

        Customer customer =
                customerRepository.findByUsers_Id(user.getId());

        if (customer == null) {
            throw new BadRequestException("Customer not found");
        }

        if (customer.getPresentDistrictId() == null) {
            throw new BadRequestException(
                    "Customer district not found");
        }

        if (!serviceMasterRepository.existsById(serviceId)) {
            throw new BadRequestException("Invalid service");
        }

        // need changes (add filter of isActive / paid)
        List<ServiceProviderServices> services =
                serviceRepository
                        .getProvidersByServiceAndDistrict(
                                serviceId,
                                customer.getPresentDistrictId());

        if (services.isEmpty()) {
            return Collections.emptyList();
        }

        List<ServiceProviderDTO> response =
                new ArrayList<>();

        for (ServiceProviderServices sps : services) {

            ServiceProvider sp =
                    sps.getServiceProvider();

            ServiceProviderSamagra samagra =
                    samagraRepository
                            .findByServiceProviderId(
                                    sp.getId())
                            .orElse(null);

            ServiceProviderDTO dto =
                    new ServiceProviderDTO();

            dto.setId(sp.getId());
            dto.setUserId(sp.getUserId());

            dto.setMobileNo(sp.getMobileNo());

            dto.setBeneficiary(
                    sp.getBeneficiary());

            dto.setServiceId(
                    sps.getServiceId());

            dto.setServiceCost(
                    sps.getServiceCost());

            dto.setGstPercent(
                    sps.getGstPercent());

            dto.setServiceDescription(
                    sps.getServiceDescription());

            dto.setRating(
                    sps.getRating());

            dto.setTotalJobsCompleted(
                    sps.getTotalJobsCompleted());

            dto.setPresentDistrictId(
                    sp.getPresentDistrictId());

            dto.setPresentDistrictName(
                    sp.getPresentDistrictName());

            dto.setFullAddress(
                    sp.getFullAddress());

            if (samagra != null) {

                dto.setFirstName(
                        samagra.getFirstName());

                dto.setMiddleName(
                        samagra.getMiddleName());

                dto.setLastName(
                        samagra.getLastName());

                dto.setGender(
                        samagra.getGender());

                dto.setSamagraId(
                        samagra.getSamagraId());
            }

            response.add(dto);
        }

        return response;
    }
    
    @Transactional
    @Override
    public ResponseObject createServiceRequest(CreateServiceRequestDTO dto) {

        ResponseObject res = new ResponseObject();

        try {

            if (dto == null) {
                throw new BadRequestException("Request body is missing");
            }

            // ===================================================
            // LOGIN USER
            // ===================================================

            User userDetails = SUPUtil.getUserDetail();

            if (userDetails == null || userDetails.getUsername() == null) {
                throw new BadRequestException("User not logged in");
            }

            Users user = userRepository.findByUsername(userDetails.getUsername());

            if (user == null) {
                throw new BadRequestException("User not found");
            }

            if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
                throw new BadRequestException("User not active");
            }

            // ===================================================
            // VALIDATIONS
            // ===================================================

            if (dto.getServiceId() == null) {
                throw new BadRequestException("Service ID required");
            }

//            if (dto.getPincode() == null ||
//                    !dto.getPincode().matches("\\d{6}")) {
//                throw new BadRequestException("Invalid pincode");
//            }

            if (dto.getPreferredDate() == null ||
                    dto.getPreferredDate().isBefore(LocalDate.now())) {
                throw new BadRequestException("Invalid preferred date");
            }

            if (dto.getPreferredStartTime() == null ||
                    dto.getPreferredEndTime() == null) {
                throw new BadRequestException("Preferred time required");
            }

            if (!dto.getPreferredEndTime()
                    .isAfter(dto.getPreferredStartTime())) {
                throw new BadRequestException("Invalid time range");
            }

            // ===================================================
            // SERVICE CHECK
            // ===================================================

            if (!serviceMasterRepository.existsById(dto.getServiceId())) {
                throw new BadRequestException("Invalid service");
            }

            // ===================================================
            // OVERLAPPING CHECK
            // ===================================================

            List<String> activeStatuses = List.of(
                    AssignmentStatus.PENDING,
                    AssignmentStatus.ACCEPTED,
                    AssignmentStatus.IN_PROGRESS
            );

            boolean overlap =
                    serviceRequestRepository.existsOverlappingRequest(
                            user.getId(),
                            dto.getServiceId(),
                            dto.getPreferredDate(),
                            dto.getPreferredStartTime(),
                            dto.getPreferredEndTime(),
                            activeStatuses
                    );

            if (overlap) {
                throw new BadRequestException(
                        "You already have a request for this service in selected time slot"
                );
            }
            
            Customer customer =
                    customerRepository.findByUsers_Id(user.getId());

            
            if (customer == null) {
                throw new BadRequestException("Customer not found");
            }

            if (customer.getPresentDistrictId() == null) {
                throw new BadRequestException(
                        "Customer district not available");
            }

            Long districtId =
                    customer.getPresentDistrictId();
            
            Long selectedProviderId = dto.getSelectedProviderId();

            List<ServiceProvider> providers = new ArrayList<>();

            // ===================================================
            // SPECIFIC PROVIDER CASE
            // ===================================================

            if (selectedProviderId != null) {

                ServiceProvider provider =
                        serviceProviderRepository.findById(selectedProviderId)
                                .orElseThrow(() ->
                                        new BadRequestException(
                                                "Selected provider not found"));

                if (!"APPROVED".equalsIgnoreCase(
                        provider.getApprovalStatus())) {
                    throw new BadRequestException(
                            "Selected provider is not approved");
                }

                boolean serviceExists =
                		serviceRepository //ServiceProviderServicesRepository
                                .existsByServiceProviderIdAndServiceIdAndApprovalStatus(
                                        provider.getId(),
                                        dto.getServiceId(),
                                        "APPROVED"
                                );
                
                // after payment integration we will use this 
               /* boolean serviceExists =
                        serviceRepository
                                .existsByServiceProviderIdAndServiceIdAndApprovalStatusAndIsEnable(
                                        provider.getId(),
                                        dto.getServiceId(),
                                        "APPROVED",
                                        true
                                );*/
                //--------------

                if (!serviceExists) {
                    throw new BadRequestException(
                            "Selected provider does not provide this service");
                }

//                if (!dto.getPincode()
//                        .equalsIgnoreCase(provider.getPincode())) {
//                    throw new BadRequestException(
//                            "Selected provider not available in this area");
//                }
                if (!districtId.equals(
                        provider.getPresentDistrictId())) {

                    throw new BadRequestException(
                            "Selected provider not available in your district");
                }

                providers.add(provider);

            }

            // ===================================================
            // BROADCAST CASE
            // ===================================================

            else {

//                providers =
//                        serviceProviderRepository.getProvidersByService(
//                                dto.getServiceId(),
//                                dto.getPincode()
//                        );
            	providers =
            	        serviceProviderRepository
            	                .getProvidersByService(
            	                        dto.getServiceId(),
            	                        districtId
            	                );

                if (providers == null || providers.isEmpty()) {
                    throw new BadRequestException(
                            "No service provider available in your area");
                }
            }

            // ===================================================
            // SAVE REQUEST
            // ===================================================

            ServiceRequest request = new ServiceRequest();

            request.setUserId(user.getId());
            request.setServiceId(dto.getServiceId());
            request.setRequestDescription(dto.getRequestDescription());
            request.setPreferredDate(dto.getPreferredDate());
            request.setPreferredStartTime(dto.getPreferredStartTime());
            request.setPreferredEndTime(dto.getPreferredEndTime());
            request.setServiceAddress(customer.getPermanentFullAddress());
       //     System.out.println("service address"+customer.getPermanentFullAddress());
//            request.setPincode(dto.getPincode());
            request.setPincode( customer.getPresentPinCode());
            request.setStatus(AssignmentStatus.PENDING);

            serviceRequestRepository.save(request);

//            Customer customer =
//                    customerRepository.findByUsers_Id(user.getId());

//            if(customer == null){
//                throw new BadRequestException("Customer not found");
//            }

            Long customerId = customer.getId();
            // ===================================================
            // ASSIGNMENTS
            // ===================================================

            for (ServiceProvider provider : providers) {

                ServiceRequestAssignment assignment =
                        new ServiceRequestAssignment();

                assignment.setRequestId(request.getId());
                assignment.setProviderId(provider.getId());
                assignment.setCustomerId(customerId); 
                assignment.setStatus(AssignmentStatus.PENDING);

                serviceRequestAssignmentRepository.save(assignment);
            }

            res.setStatus(true);
            res.setMessage("Service request created successfully");
            res.setObject(request.getId());

        }
        catch (BadRequestException e) {

            res.setStatus(false);
            res.setMessage(e.getMessage());

        }
        catch (Exception e) {

            e.printStackTrace();

            res.setStatus(false);
            res.setMessage("Something went wrong");
        }

        return res;
    }
    
    @Transactional
    @Override
    public ResponseObject cancelServiceRequest(
            CancelServiceRequestDTO dto) {

        ResponseObject res = new ResponseObject();

        try {

            // ==================================================
            // REQUEST VALIDATION
            // ==================================================

            if (dto == null) {
                throw new BadRequestException(
                        "Request body is missing");
            }

            if (dto.getRequestId() == null) {
                throw new BadRequestException(
                        "Request id is required");
            }

            // ==================================================
            // LOGIN USER
            // ==================================================

            User userDetails = SUPUtil.getUserDetail();

            if (userDetails == null ||
                    userDetails.getUsername() == null) {

                throw new BadRequestException(
                        "User not logged in");
            }

            Users user = userRepository
                    .findByUsername(userDetails.getUsername());

            if (user == null) {
                throw new BadRequestException(
                        "User not found");
            }

            // ==================================================
            // REQUEST FETCH
            // ==================================================

            ServiceRequest request =
                    serviceRequestRepository
                            .findById(dto.getRequestId())
                            .orElseThrow(() ->
                                    new BadRequestException(
                                            "Service request not found"));

            // ==================================================
            // OWNER VALIDATION
            // ==================================================

            if (!request.getUserId().equals(user.getId())) {

                throw new BadRequestException(
                        "You are not authorized to cancel this request");
            }

            // ==================================================
            // ALREADY CLOSED VALIDATIONS
            // ==================================================

            if (AssignmentStatus.CANCELLED
                    .equalsIgnoreCase(request.getStatus())) {

                throw new BadRequestException(
                        "Request already cancelled");
            }

            if (AssignmentStatus.EXPIRED
                    .equalsIgnoreCase(request.getStatus())) {

                throw new BadRequestException(
                        "Request already expired");
            }

            if (AssignmentStatus.COMPLETED
                    .equalsIgnoreCase(request.getStatus())) {

                throw new BadRequestException(
                        "Completed request cannot be cancelled");
            }

            if (AssignmentStatus.IN_PROGRESS
                    .equalsIgnoreCase(request.getStatus())) {

                throw new BadRequestException(
                        "In-progress request cannot be cancelled");
            }

            // ==================================================
            // ACCEPTED CASE
            // REASON MANDATORY
            // ==================================================

            if (AssignmentStatus.ACCEPTED
                    .equalsIgnoreCase(request.getStatus())) {

                if (dto.getCancellationReason() == null ||
                        dto.getCancellationReason().trim().isEmpty()) {

                    throw new BadRequestException(
                            "Cancellation reason is required");
                }
            }

            // ==================================================
            // CANCEL REQUEST
            // ==================================================

            request.setStatus(
                    AssignmentStatus.CANCELLED);

            request.setCancellationReason(
                    dto.getCancellationReason());

        
            request.setCancelledDate(LocalDateTime.now());

            serviceRequestRepository.save(request);

            // ==================================================
            // UPDATE ASSIGNMENTS
            // ==================================================

            List<ServiceRequestAssignment> assignments =
                    serviceRequestAssignmentRepository
                            .findByRequestId(request.getId());

            for (ServiceRequestAssignment assignment
                    : assignments) {

                String status =
                        assignment.getStatus();

                if (AssignmentStatus.PENDING
                        .equalsIgnoreCase(status)

                        ||

                        AssignmentStatus.ACCEPTED
                                .equalsIgnoreCase(status)) {

                    assignment.setStatus(
                            AssignmentStatus.CANCELLED);

                   

                    serviceRequestAssignmentRepository
                            .save(assignment);

                    // ==========================================
                    // TODO
                    // SEND PUSH NOTIFICATION
                    // SEND SMS
                    // SEND APP NOTIFICATION
                    //
                    // "Customer has cancelled
                    // the service request."
                    //
                    // Notification will be
                    // implemented later.
                    // ==========================================
                }
            }

            res.setStatus(true);
            res.setMessage(
                    "Service request cancelled successfully");

        }
        catch (BadRequestException e) {

            res.setStatus(false);
            res.setMessage(e.getMessage());
        }
        catch (Exception e) {

            e.printStackTrace();

            res.setStatus(false);
            res.setMessage("Something went wrong");
        }

        return res;
    }
    
    @Override
    public ResponseObject getMyServiceRequests(
            Integer page,
            Integer size,
            String status) {

        ResponseObject res = new ResponseObject();

        try {

            // ==========================================
            // LOGIN USER
            // ==========================================

            User loginUser =
                    SUPUtil.getUserDetail();

            if (loginUser == null
                    || loginUser.getUsername() == null) {

                throw new BadRequestException(
                        "User not logged in");
            }

            Users user =
                    userRepository.findByUsername(
                            loginUser.getUsername());

            if (user == null) {

                throw new BadRequestException(
                        "User not found");
            }

            Pageable pageable =
                    PageRequest.of(
                            page,
                            size,
                            Sort.by("createdDate")
                                    .descending());

            Page<ServiceRequest> requestPage =
                    serviceRequestRepository
                            .findCustomerRequests(
                                    user.getId(),
                                    status,
                                    pageable);

            List<ServiceRequest> requests =
                    requestPage.getContent();

            if (requests.isEmpty()) {

                res.setStatus(true);
                res.setMessage("No records found");
                res.setObject(requestPage);

                return res;
            }

            // ==========================================
            // REQUEST IDS
            // ==========================================

            List<Long> requestIds =
                    requests.stream()
                            .map(sr -> sr.getId().longValue())
                            .toList();

            // ==========================================
            // FETCH ASSIGNMENTS
            // ==========================================

            List<ServiceRequestAssignment> assignments =
                    serviceRequestAssignmentRepository
                            .findByRequestIdIn(
                                    requestIds);

            // ==========================================
            // PROVIDER IDS
            // ==========================================

            List<Long> providerIds =
                    assignments.stream()
                            .map(ServiceRequestAssignment::getProviderId)
                            .distinct()
                            .toList();

            // ==========================================
            // FETCH PROVIDERS
            // ==========================================

            List<ServiceProviderSamagra> providers =
                    samagraRepository
                            .findByServiceProviderIdIn(
                                    providerIds);

            Map<Long, ServiceProviderSamagra> providerMap =
                    providers.stream()
                            .collect(Collectors.toMap(
                                    p -> p.getServiceProvider().getId(),
                                    Function.identity()
                            ));

            // ==========================================
            // GROUP ASSIGNMENTS
            // ==========================================

            Map<Long,
                    List<ServiceRequestAssignment>>
                    assignmentMap =

                    assignments.stream()
                            .collect(Collectors.groupingBy(
                                    ServiceRequestAssignment::getRequestId));

            // ==========================================
            // RESPONSE DTO
            // ==========================================

            List<CreateServiceRequestDTO> response =
                    new ArrayList<>();

            for (ServiceRequest request : requests) {

                CreateServiceRequestDTO dto =
                        new CreateServiceRequestDTO();

                dto.setRequestId(
                        request.getId().longValue());

                dto.setServiceId(
                        request.getServiceId().longValue());

                dto.setRequestDescription(
                        request.getRequestDescription());

                dto.setPreferredDate(
                        request.getPreferredDate());

                dto.setPreferredStartTime(
                        request.getPreferredStartTime());

                dto.setPreferredEndTime(
                        request.getPreferredEndTime());

                dto.setServiceAddress(
                        request.getServiceAddress());

                dto.setPincode(
                        request.getPincode());

                dto.setStatus(
                        request.getStatus());

                dto.setCancellationReason(
                        request.getCancellationReason());

                dto.setCancelledDate(
                        request.getCancelledDate());

                dto.setCreatedDate(
                        request.getCreatedDate());

                // ==========================
                // SERVICE NAME
                // ==========================

                ServiceMaster service =
                        serviceMasterRepository
                                .findById(
                                        request.getServiceId())
                                .orElse(null);

                if (service != null) {

                    dto.setServiceName(
                            service.getServiceName());
                }

                // ==========================
                // ASSIGNMENTS
                // ==========================

                List<ServiceRequestAssignmentDto>
                        assignmentDtos =
                        new ArrayList<>();

                List<ServiceRequestAssignment>
                        requestAssignments =
                        assignmentMap.getOrDefault(
                                request.getId().longValue(),
                                Collections.emptyList());

                for (ServiceRequestAssignment assignment
                        : requestAssignments) {

                    ServiceRequestAssignmentDto adto =
                            new ServiceRequestAssignmentDto();

                    adto.setAssignmentId(
                            assignment.getId());

                    adto.setRequestId(
                            assignment.getRequestId());

                    adto.setProviderId(
                            assignment.getProviderId());

                    adto.setStatus(
                            assignment.getStatus());

                    adto.setRemarks(
                            assignment.getRemarks());

                    adto.setVerificationCode(
                            assignment.getVerificationCode());

                    adto.setResponseDate(
                            assignment.getResponseDate());

                    ServiceProviderSamagra provider =
                            providerMap.get(
                                    assignment.getProviderId());

                    if (provider != null) {

                        String providerName =
                                (provider.getFirstName() == null
                                        ? ""
                                        : provider.getFirstName())
                                        + " "
                                        +
                                        (provider.getMiddleName() == null
                                                ? ""
                                                : provider.getMiddleName())
                                        + " "
                                        +
                                        (provider.getLastName() == null
                                                ? ""
                                                : provider.getLastName());

                        adto.setProviderName(
                                providerName.trim());
                    }

                    assignmentDtos.add(adto);
                }

                dto.setAssignments(
                        assignmentDtos);

                response.add(dto);
            }

            Map<String, Object> result =
                    new HashMap<>();

            result.put(
                    "content",
                    response);

            result.put(
                    "currentPage",
                    requestPage.getNumber());

            result.put(
                    "pageSize",
                    requestPage.getSize());

            result.put(
                    "totalElements",
                    requestPage.getTotalElements());

            result.put(
                    "totalPages",
                    requestPage.getTotalPages());

            res.setStatus(true);
            res.setMessage(
                    "Service requests fetched successfully");

            res.setObject(result);

        }
        catch (BadRequestException e) {

            res.setStatus(false);
            res.setMessage(e.getMessage());
        }
        catch (Exception e) {

            e.printStackTrace();

            res.setStatus(false);
            res.setMessage("Something went wrong");
        }

        return res;
    }
    
    
    @Override
    public ResponseObject getSPAssignments(
            Integer page,
            Integer size,
            String status,
            Long serviceId) {

        ResponseObject res = new ResponseObject();

        try {

            User userDetails = SUPUtil.getUserDetail();
        	if (userDetails == null) {

        		res.setStatus(false);
        		res.setMessage("User not logged in");

        	    return res;
        	}


            Users user =
                    userRepository.findByUsername(
                            userDetails.getUsername());

        
        

        	if (user == null) {

        		res.setStatus(false);
        		res.setMessage("User not found");

        	    return res;
        	}

            ServiceProvider provider =
                    serviceProviderRepository
                            .findByUserId(user.getId());


            
            Pageable pageable =
                    PageRequest.of(page, size);
            Page<ServiceProviderAssignmentResponseDTO> result =
                    serviceRequestAssignmentRepository
                            .fetchProviderAssignments(
                                    provider.getId(),
                                    status,
                                    serviceId,
                                    pageable);

            Map<String,Object> response =
                    new HashMap<>();

            response.put(
                    "content",
                    result.getContent());

            response.put(
                    "totalElements",
                    result.getTotalElements());

            response.put(
                    "totalPages",
                    result.getTotalPages());

            response.put(
                    "currentPage",
                    result.getNumber());

            response.put(
                    "pageSize",
                    result.getSize());

            res.setStatus(true);
            res.setMessage(
                    "Assignments fetched successfully");

            res.setObject(response);

        }
        catch (Exception e) {

            res.setStatus(false);
            res.setMessage(e.getMessage());
        }

        return res;
    }
   
    
    @Transactional
    @Override
    public ResponseObject takeAssignmentAction(
            AssignmentActionResponseDTO request) {

        ResponseObject response = new ResponseObject();

        try {

            // =====================================================
            // BASIC VALIDATION
            // =====================================================

            if (request.getAssignmentId() == null) {

                response.setStatus(false);
                response.setMessage("Assignment Id is required");
                return response;
            }

            if (request.getStatus() == null
                    || request.getStatus().trim().isEmpty()) {

                response.setStatus(false);
                response.setMessage("Status is required");
                return response;
            }

            String status =
                    request.getStatus()
                            .trim()
                            .toUpperCase();

            if (!AssignmentStatus.ACCEPTED.equals(status)
                    && !AssignmentStatus.REJECTED.equals(status)) {

                response.setStatus(false);
                response.setMessage(
                        "Allowed values are ACCEPTED or REJECTED");
                return response;
            }

            if (AssignmentStatus.REJECTED.equals(status)
                    && (request.getRemarks() == null
                    || request.getRemarks().trim().isEmpty())) {

                response.setStatus(false);
                response.setMessage(
                        "Remarks are mandatory while rejecting assignment");

                return response;
            }

            // =====================================================
            // LOGGED IN SERVICE PROVIDER
            // =====================================================

            User userDetails = SUPUtil.getUserDetail();

            Users user =
                    userRepository.findByUsername(
                            userDetails.getUsername());

            ServiceProvider provider =
                    serviceProviderRepository.findByUserId(
                            user.getId());

            if (provider == null) {

                response.setStatus(false);
                response.setMessage("Service provider not found");
                return response;
            }

            // =====================================================
            // FETCH ASSIGNMENT
            // =====================================================

            ServiceRequestAssignment assignment =
                    serviceRequestAssignmentRepository
                            .findById(request.getAssignmentId())
                            .orElse(null);

            if (assignment == null) {

                response.setStatus(false);
                response.setMessage("Assignment not found");
                return response;
            }

            // =====================================================
            // OWNERSHIP VALIDATION
            // =====================================================

            if (!assignment.getProviderId()
                    .equals(provider.getId())) {

                response.setStatus(false);
                response.setMessage(
                        "You are not authorized to perform this action");

                return response;
            }

            // =====================================================
            // ONLY PENDING ASSIGNMENTS ALLOWED
            // =====================================================

            if (!AssignmentStatus.PENDING.equalsIgnoreCase(
                    assignment.getStatus())) {

                response.setStatus(false);
                response.setMessage(
                        "Action can only be taken on PENDING assignments");

                return response;
            }

            // =====================================================
            // FETCH REQUEST
            // =====================================================

            ServiceRequest serviceRequest =
                    serviceRequestRepository
                            .findById(assignment.getRequestId())
                            .orElse(null);

            if (serviceRequest == null) {

                response.setStatus(false);
                response.setMessage("Service request not found");
                return response;
            }

            // =====================================================
            // ACCEPT FLOW
            // =====================================================

            if (AssignmentStatus.ACCEPTED.equals(status)) {

                assignment.setStatus(
                        AssignmentStatus.ACCEPTED);

                assignment.setRemarks(null);

                serviceRequestAssignmentRepository
                        .save(assignment);

                serviceRequest.setStatus(
                        AssignmentStatus.ACCEPTED);

                serviceRequestRepository
                        .save(serviceRequest);

                List<ServiceRequestAssignment> assignments =
                        serviceRequestAssignmentRepository
                                .findByRequestId(
                                        assignment.getRequestId());

                for (ServiceRequestAssignment otherAssignment
                        : assignments) {

                    if (!otherAssignment.getId()
                            .equals(assignment.getId())
                            && AssignmentStatus.PENDING.equalsIgnoreCase(
                                    otherAssignment.getStatus())) {

                        otherAssignment.setStatus(
                                AssignmentStatus.EXPIRED);

                        serviceRequestAssignmentRepository
                                .save(otherAssignment);
                        
                        //notify customer that accepted by this sp 
                    }
                }

                response.setStatus(true);
                response.setMessage(
                        "Assignment accepted successfully");

                return response;
            }

            // =====================================================
            // REJECT FLOW
            // =====================================================

            if (AssignmentStatus.REJECTED.equals(status)) {

                assignment.setStatus(
                        AssignmentStatus.REJECTED);

                assignment.setRemarks(
                        request.getRemarks().trim());

                serviceRequestAssignmentRepository
                        .save(assignment);
                //notify customer that rejected by this sp due to reason(remark)

                List<ServiceRequestAssignment> assignments =
                        serviceRequestAssignmentRepository
                                .findByRequestId(
                                        assignment.getRequestId());

                boolean allRejected = true;

                for (ServiceRequestAssignment item
                        : assignments) {

                    if (!AssignmentStatus.REJECTED
                            .equalsIgnoreCase(
                                    item.getStatus())) {

                        allRejected = false;
                        break;
                    }
                }

                // All providers rejected

                if (allRejected) {

                    serviceRequest.setStatus(
                            AssignmentStatus.REJECTED);

                    serviceRequestRepository
                            .save(serviceRequest);
                    //notify customer that Rejected by all sp 
                }

                response.setStatus(true);
                response.setMessage(
                        "Assignment rejected successfully");

                return response;
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(false);
            response.setMessage(
                    "Something went wrong");
        }

        return response;
    }
    
    @Transactional
    @Override
    public ResponseObject sendStartServiceOtp(
            Long assignmentId) {

        ResponseObject response = new ResponseObject();

        try {
        	User userDetails = SUPUtil.getUserDetail();

        	if (userDetails == null) {

        	    response.setStatus(false);
        	    response.setMessage("User not logged in");

        	    return response;
        	}

        	Users user =
        	        userRepository.findByUsername(
        	                userDetails.getUsername());

        	if (user == null) {

        	    response.setStatus(false);
        	    response.setMessage("User not found");

        	    return response;
        	}

            // ====================================
            // VALIDATION
            // ====================================

            if (assignmentId == null) {

                response.setStatus(false);
                response.setMessage(
                        "Assignment Id is required");

                return response;
            }

            // ====================================
            // LOGGED IN PROVIDER
            // ====================================

//            User userDetails =
//                    SUPUtil.getUserDetail();
//
//            Users user =
//                    userRepository.findByUsername(
//                            userDetails.getUsername());

            ServiceProvider provider =
                    serviceProviderRepository
                            .findByUserId(user.getId());

            if (provider == null) {

                response.setStatus(false);
                response.setMessage(
                        "Service Provider not found");

                return response;
            }

            // ====================================
            // ASSIGNMENT
            // ====================================

            ServiceRequestAssignment assignment =
                    serviceRequestAssignmentRepository
                            .findById(assignmentId)
                            .orElse(null);

            if (assignment == null) {

                response.setStatus(false);
                response.setMessage(
                        "Assignment not found");

                return response;
            }

            // ====================================
            // OWNERSHIP CHECK
            // ====================================

            if (!provider.getId().equals(
                    assignment.getProviderId())) {

                response.setStatus(false);
                response.setMessage(
                        "You are not authorized");

                return response;
            }

            // ====================================
            // ASSIGNMENT STATUS CHECK
            // ====================================

            if (!AssignmentStatus.ACCEPTED
                    .equalsIgnoreCase(
                            assignment.getStatus())) {

                response.setStatus(false);
                response.setMessage(
                        "OTP can only be sent for ACCEPTED assignments");

                return response;
            }

            // ====================================
            // SERVICE REQUEST
            // ====================================

            ServiceRequest serviceRequest =
                    serviceRequestRepository
                            .findById(
                                    assignment.getRequestId())
                            .orElse(null);

            if (serviceRequest == null) {

                response.setStatus(false);
                response.setMessage(
                        "Service request not found");

                return response;
            }

            if (!AssignmentStatus.ACCEPTED
                    .equalsIgnoreCase(
                            serviceRequest.getStatus())) {

                response.setStatus(false);
                response.setMessage(
                        "Service request is not in ACCEPTED state");

                return response;
            }

            // ====================================
            // CUSTOMER
            // ====================================

            Customer customer =
                    customerRepository
                            .findById(
                                    assignment.getCustomerId())
                            .orElse(null);

            if (customer == null) {

                response.setStatus(false);
                response.setMessage(
                        "Customer not found");

                return response;
            }

            if (customer.getMobileNo() == null
                    || customer.getMobileNo()
                    .trim()
                    .isEmpty()) {

                response.setStatus(false);
                response.setMessage(
                        "Customer mobile number not found");

                return response;
            }

            // ====================================
            // SEND OTP
            // ====================================

            String otp =
                    commonService
                            .generateAndSendOTPMobileNumber(
                                    customer.getMobileNo());

            assignment.setVerificationCode(
                    otp);

            serviceRequestAssignmentRepository
                    .save(assignment);

            response.setStatus(true);
            response.setMessage(
                    "OTP sent successfully");

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(false);
            response.setMessage(
                    "Something went wrong");

            return response;
        }
    }
    
    @Transactional
    @Override
    public ResponseObject verifyStartServiceOtp(
            Long assignmentId,
            String otp) {

        ResponseObject response = new ResponseObject();

        try {User userDetails = SUPUtil.getUserDetail();

    	if (userDetails == null) {

    	    response.setStatus(false);
    	    response.setMessage("User not logged in");

    	    return response;
    	}

    	Users user =
    	        userRepository.findByUsername(
    	                userDetails.getUsername());

    	if (user == null) {

    	    response.setStatus(false);
    	    response.setMessage("User not found");

    	    return response;
    	}

            // ====================================
            // VALIDATION
            // ====================================

            if (assignmentId == null) {

                response.setStatus(false);
                response.setMessage(
                        "Assignment Id is required");

                return response;
            }

            if (otp == null
                    || otp.trim().isEmpty()) {

                response.setStatus(false);
                response.setMessage(
                        "OTP is required");

                return response;
            }

            // ====================================
            // LOGGED IN PROVIDER
            // ====================================

//            User userDetails =
//                    SUPUtil.getUserDetail();
//
//            Users user =
//                    userRepository.findByUsername(
//                            userDetails.getUsername());

            ServiceProvider provider =
                    serviceProviderRepository
                            .findByUserId(user.getId());

            if (provider == null) {

                response.setStatus(false);
                response.setMessage(
                        "Service Provider not found");

                return response;
            }

            // ====================================
            // ASSIGNMENT
            // ====================================

            ServiceRequestAssignment assignment =
                    serviceRequestAssignmentRepository
                            .findById(assignmentId)
                            .orElse(null);

            if (assignment == null) {

                response.setStatus(false);
                response.setMessage(
                        "Assignment not found");

                return response;
            }

            // ====================================
            // OWNERSHIP CHECK
            // ====================================

            if (!provider.getId().equals(
                    assignment.getProviderId())) {

                response.setStatus(false);
                response.setMessage(
                        "You are not authorized");

                return response;
            }

            // ====================================
            // STATUS CHECK
            // ====================================

            if (AssignmentStatus.IN_PROGRESS
                    .equalsIgnoreCase(
                            assignment.getStatus())) {

                response.setStatus(false);
                response.setMessage(
                        "Service is already in progress");

                return response;
            }

            if (!AssignmentStatus.ACCEPTED
                    .equalsIgnoreCase(
                            assignment.getStatus())) {

                response.setStatus(false);
                response.setMessage(
                        "OTP can only be verified for ACCEPTED assignments");

                return response;
            }

            // ====================================
            // OTP CHECK
            // ====================================

            if (assignment.getVerificationCode() == null
                    || assignment.getVerificationCode()
                    .trim()
                    .isEmpty()) {

                response.setStatus(false);
                response.setMessage(
                        "OTP not generated yet");

                return response;
            }

            if (!assignment.getVerificationCode()
                    .equals(otp.trim())) {

                response.setStatus(false);
                response.setMessage(
                        "Invalid OTP");

                return response;
            }

            // ====================================
            // SERVICE REQUEST
            // ====================================

            ServiceRequest serviceRequest =
                    serviceRequestRepository
                            .findById(
                                    assignment.getRequestId())
                            .orElse(null);

            if (serviceRequest == null) {

                response.setStatus(false);
                response.setMessage(
                        "Service request not found");

                return response;
            }

            // ====================================
            // UPDATE ASSIGNMENT
            // ====================================

            assignment.setStatus(
                    AssignmentStatus.IN_PROGRESS);

//            assignment.setVerificationCode(
//                    null);

            serviceRequestAssignmentRepository
                    .save(assignment);

            // ====================================
            // UPDATE REQUEST
            // ====================================

            serviceRequest.setStatus(
                    AssignmentStatus.IN_PROGRESS);

            serviceRequestRepository
                    .save(serviceRequest);

            response.setStatus(true);
            response.setMessage(
                    "OTP verified successfully. Service started.");

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(false);
            response.setMessage(
                    "Something went wrong");

            return response;
        }
    }
    
    
    @Transactional
    @Override
    public ResponseObject completeService(
            Long assignmentId) {

        ResponseObject response =
                new ResponseObject();

        try {

            // =====================================
            // VALIDATION
            // =====================================

            if (assignmentId == null) {

                response.setStatus(false);
                response.setMessage(
                        "Assignment Id is required");

                return response;
            }

            // =====================================
            // LOGGED IN USER
            // =====================================

            User userDetails =
                    SUPUtil.getUserDetail();

            if (userDetails == null
                    || userDetails.getUsername() == null) {

                response.setStatus(false);
                response.setMessage(
                        "User not logged in");

                return response;
            }

            Users user =
                    userRepository.findByUsername(
                            userDetails.getUsername());

            if (user == null) {

                response.setStatus(false);
                response.setMessage(
                        "User not found");

                return response;
            }

            ServiceProvider provider =
                    serviceProviderRepository
                            .findByUserId(user.getId());

            if (provider == null) {

                response.setStatus(false);
                response.setMessage(
                        "Service Provider not found");

                return response;
            }

            // =====================================
            // FETCH ASSIGNMENT
            // =====================================

            ServiceRequestAssignment assignment =
                    serviceRequestAssignmentRepository
                            .findById(assignmentId)
                            .orElse(null);

            if (assignment == null) {

                response.setStatus(false);
                response.setMessage(
                        "Assignment not found");

                return response;
            }

            // =====================================
            // OWNERSHIP CHECK
            // =====================================

            if (!provider.getId()
                    .equals(
                            assignment.getProviderId())) {

                response.setStatus(false);
                response.setMessage(
                        "You are not authorized to complete this service");

                return response;
            }

            // =====================================
            // ASSIGNMENT STATUS CHECK
            // =====================================

            if (!AssignmentStatus.IN_PROGRESS
                    .equalsIgnoreCase(
                            assignment.getStatus())) {

                response.setStatus(false);
                response.setMessage(
                        "Only IN_PROGRESS services can be completed");

                return response;
            }

            // =====================================
            // FETCH SERVICE REQUEST
            // =====================================

            ServiceRequest serviceRequest =
                    serviceRequestRepository
                            .findById(
                                    assignment.getRequestId())
                            .orElse(null);

            if (serviceRequest == null) {

                response.setStatus(false);
                response.setMessage(
                        "Service request not found");

                return response;
            }

            // =====================================
            // REQUEST STATUS CHECK
            // =====================================

            if (!AssignmentStatus.IN_PROGRESS
                    .equalsIgnoreCase(
                            serviceRequest.getStatus())) {

                response.setStatus(false);
                response.setMessage(
                        "Service request is not in progress");

                return response;
            }

            // =====================================
            // COMPLETE SERVICE
            // =====================================

            assignment.setStatus(
                    AssignmentStatus.COMPLETED);

            serviceRequestAssignmentRepository
                    .save(assignment);

            serviceRequest.setStatus(
                    AssignmentStatus.COMPLETED);

            serviceRequestRepository
                    .save(serviceRequest);
         // =====================================
         // UPDATE PROVIDER JOB COUNT
         // =====================================

         Integer totalJobsCompleted =
                 provider.getTotalJobsCompleted();

         if (totalJobsCompleted == null) {

             totalJobsCompleted = 0;
         }

         provider.setTotalJobsCompleted(
                 totalJobsCompleted + 1);

         serviceProviderRepository.save(provider);
         
      // =====================================
      // UPDATE SERVICE LEVEL JOB COUNT
      // =====================================

      Long serviceId =
              serviceRequest.getServiceId();

      Optional<ServiceProviderServices> serviceMappingOpt =
              serviceRepository
                      .findByServiceProvider_IdAndServiceId(
                              provider.getId(),
                              serviceId);

      if (serviceMappingOpt.isPresent()) {

          ServiceProviderServices serviceMapping =
                  serviceMappingOpt.get();

          Integer serviceCompletedJobs =
                  serviceMapping.getTotalJobsCompleted();

          if (serviceCompletedJobs == null) {
              serviceCompletedJobs = 0;
          }

          serviceMapping.setTotalJobsCompleted(
                  serviceCompletedJobs + 1);

          serviceRepository.save(serviceMapping);
      }
         

            // =====================================
            // SUCCESS
            // =====================================

            response.setStatus(true);
            response.setMessage(
                    "Service completed successfully");

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(false);
            response.setMessage(
                    "Something went wrong");

            return response;
        }
    }
    
    @Transactional(rollbackFor = Exception.class)
    @Override
    public ResponseObject addProviderServices(
            List<ServiceMappingDto> services,
            List<MultipartFile> files) {

        ResponseObject response =
                new ResponseObject();

        try {

            // =====================================================
            // LOGIN USER
            // =====================================================

            User userDetails =
                    SUPUtil.getUserDetail();

            if (userDetails == null
                    || userDetails.getUsername() == null) {

                response.setStatus(false);
                response.setMessage(
                        "User not logged in");

                return response;
            }

            Users user =
                    userRepository.findByUsername(
                            userDetails.getUsername());

            if (user == null) {

                response.setStatus(false);
                response.setMessage(
                        "User not found");

                return response;
            }

            ServiceProvider provider =
                    serviceProviderRepository
                            .findByUserId(user.getId());

            if (provider == null) {

                response.setStatus(false);
                response.setMessage(
                        "Service Provider not found");

                return response;
            }

            // =====================================================
            // PROVIDER APPROVED CHECK
            // =====================================================

            if (!"APPROVED".equalsIgnoreCase(
                    provider.getApprovalStatus())) {

                response.setStatus(false);
                response.setMessage(
                        "Provider is not approved");

                return response;
            }

            // =====================================================
            // SERVICE VALIDATION
            // =====================================================

            if (services == null
                    || services.isEmpty()) {

                response.setStatus(false);
                response.setMessage(
                        "Please select at least one service");

                return response;
            }

            // =====================================================
            // SAVE SERVICES
            // =====================================================

            for (int i = 0;
                 i < services.size();
                 i++) {

                ServiceMappingDto dto =
                        services.get(i);

                if (dto.getServiceId() == null) {

                    response.setStatus(false);
                    response.setMessage(
                            "Service Id is required");

                    return response;
                }

                if (dto.getServiceDescription() == null
                        || dto.getServiceDescription()
                        .trim()
                        .isEmpty()) {

                    response.setStatus(false);
                    response.setMessage(
                            "Service description is required");

                    return response;
                }

                if (dto.getServiceDescription()
                        .length() > 500) {

                    response.setStatus(false);
                    response.setMessage(
                            "Service description cannot exceed 500 characters");

                    return response;
                }

                // ==========================================
                // DUPLICATE CHECK
                // ==========================================

                boolean exists =
                        serviceRepository
                                .existsByServiceProvider_IdAndServiceId(
                                        provider.getId(),
                                        dto.getServiceId());

                if (exists) {

                    response.setStatus(false);
                    response.setMessage(
                            "Service already added");

                    return response;
                }

                // ==========================================
                // FETCH MASTER SERVICE
                // ==========================================

                ServiceMaster mstService =
                		serviceMasterRepository
                                .findById(
                                        dto.getServiceId())
                                .orElse(null);

                if (mstService == null) {

                    response.setStatus(false);
                    response.setMessage(
                            "Invalid Service");

                    return response;
                }

                // ==========================================
                // SAVE SERVICE
                // ==========================================

                ServiceProviderServices service =
                        new ServiceProviderServices();

                service.setServiceProvider(
                        provider);

                service.setServiceId(
                        mstService.getId());

                service.setCategoryId(
                        mstService.getCategoryId());

                service.setSubcategoryId(
                        mstService.getSubcategoryId());

                service.setServiceDescription(
                        dto.getServiceDescription());

                service.setServiceCost(
                        dto.getServiceCost());

//                service.setGstPercent(
//                        mstService.getServiceGstPercent());

//                service.setSubscriptionAmount(
//                        mstService.getServiceSubscriptionAmount());

                service.setApprovalStatus(
                       AssignmentStatus.PENDING);

                //service.setRejectRemark(null);

                service.setIsEnable(false);

                service.setRating(0.0);

                service.setTotalJobsCompleted(0);

                service =
                        serviceRepository.save(
                                service);

                // ==========================================
                // DOCUMENT UPLOAD
                // ==========================================

                if (files != null
                        && files.size() > i
                        && files.get(i) != null
                        && !files.get(i).isEmpty()) {

                    MultipartFile file =
                            files.get(i);

                    Path dir =
                            Paths.get(
                                    serviceDocumentBaseDir,
                                    String.valueOf(
                                            service.getId()));

                    Files.createDirectories(dir);

                    String originalName =
                            file.getOriginalFilename();

                    String ext = "";

                    if (originalName != null
                            && originalName.contains(".")) {

                        ext =
                                originalName.substring(
                                        originalName.lastIndexOf("."));
                    }

                    String fileName =
                            "document" + ext;

                    Path target =
                            dir.resolve(fileName);

                    Files.copy(
                            file.getInputStream(),
                            target,
                            StandardCopyOption.REPLACE_EXISTING);

                    String documentUrl =
                            "/service-documents/"
                                    + service.getId()
                                    + "/"
                                    + fileName;

                    service.setDocumentPath(
                            documentUrl);

                    serviceRepository.save(
                            service);
                }
            }

            response.setStatus(true);
            response.setFlag(true);
            response.setMessage(
                    "Services added successfully and sent for approval");

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(false);
            response.setMessage(
                    "Error while adding services");
        }

        return response;
    }
    
    @Transactional
    @Override
    public ResponseObject submitFeedback(
            ServiceFeedbackDTO dto) {

        ResponseObject response =
                new ResponseObject();

        try {

            // ===============================
            // LOGIN USER
            // ===============================

            User userDetails =
                    SUPUtil.getUserDetail();

            if (userDetails == null) {

                response.setStatus(false);
                response.setMessage(
                        "User not logged in");

                return response;
            }

            Users user =
                    userRepository.findByUsername(
                            userDetails.getUsername());

            if (user == null) {

                response.setStatus(false);
                response.setMessage(
                        "User not found");

                return response;
            }

            // ===============================
            // VALIDATION
            // ===============================

            if (dto.getRequestId() == null) {

                response.setStatus(false);
                response.setMessage(
                        "Request Id is required");

                return response;
            }

            if (dto.getRating() == null) {

                response.setStatus(false);
                response.setMessage(
                        "Rating is required");

                return response;
            }

            if (dto.getRating() < 1
                    || dto.getRating() > 5) {

                response.setStatus(false);
                response.setMessage(
                        "Rating must be between 1 and 5");

                return response;
            }

            // ===============================
            // CUSTOMER
            // ===============================

            Customer customer =
                    customerRepository
                            .findByUsers_Id(
                                    user.getId());

            if (customer == null) {

                response.setStatus(false);
                response.setMessage(
                        "Customer not found");

                return response;
            }

            // ===============================
            // SERVICE REQUEST
            // ===============================

            ServiceRequest request =
                    serviceRequestRepository
                            .findById(
                                    dto.getRequestId())
                            .orElse(null);

            if (request == null) {

                response.setStatus(false);
                response.setMessage(
                        "Service request not found");

                return response;
            }

            // ===============================
            // OWNER CHECK
            // ===============================
           

            if (!request.getUserId()
                    .equals(user.getId())) {
            	
            	
            	
                response.setStatus(false);
                response.setMessage(
                        "You are not authorized");

                return response;
            }

            // ===============================
            // COMPLETED CHECK
            // ===============================

            if (!AssignmentStatus.COMPLETED
                    .equalsIgnoreCase(
                            request.getStatus())) {

                response.setStatus(false);
                response.setMessage(
                        "Feedback can only be submitted after service completion");

                return response;
            }

            // ===============================
            // DUPLICATE CHECK
            // ===============================

            if (serviceFeedbackRepository
                    .existsByRequestId(
                            request.getId())) {

                response.setStatus(false);
                response.setMessage(
                        "Feedback already submitted");

                return response;
            }

            // ===============================
            // GET COMPLETED ASSIGNMENT
            // ===============================

            ServiceRequestAssignment assignment =
                    serviceRequestAssignmentRepository
                            .findFirstByRequestIdAndStatus(
                                    request.getId(),
                                    AssignmentStatus.COMPLETED);

            if (assignment == null) {

                response.setStatus(false);
                response.setMessage(
                        "Completed assignment not found");

                return response;
            }

            // ===============================
            // SAVE FEEDBACK
            // ===============================

            ServiceFeedback feedback =
                    new ServiceFeedback();

            feedback.setRequestId(
                    request.getId());

            feedback.setCustomerId(
                    customer.getId());

            feedback.setProviderId(
                    assignment.getProviderId());

            feedback.setServiceId(
                    request.getServiceId());

            feedback.setRating(
                    dto.getRating());

            feedback.setFeedback(
                    dto.getFeedback());

            serviceFeedbackRepository
                    .save(feedback);

            response.setStatus(true);
            response.setMessage(
                    "Feedback submitted successfully");
           response.setObject(feedback);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(false);
            response.setMessage(
                    "Something went wrong");

            return response;
        }
    }
    
    @Override
    public ResponseObject getProviderRatings(
            Long providerId,
            Long serviceId) {

        ResponseObject response =
                new ResponseObject();

        try {

            if (providerId == null) {

                response.setStatus(false);
                response.setMessage(
                        "Provider Id is required");

                return response;
            }

            ServiceProvider provider =
                    serviceProviderRepository
                            .findById(providerId)
                            .orElse(null);

            if (provider == null) {

                response.setStatus(false);
                response.setMessage(
                        "Service Provider not found");

                return response;
            }

            List<ServiceFeedback> feedbacks =
                    serviceFeedbackRepository
                            .getFeedbacks(
                                    providerId,
                                    serviceId);

            double averageRating =
                    feedbacks.stream()
                            .mapToInt(
                                    ServiceFeedback::getRating)
                            .average()
                            .orElse(0.0);

            List<ReviewDTO> reviewList =
                    new ArrayList<>();

            for (ServiceFeedback feedback
                    : feedbacks) {

                ReviewDTO review =
                        new ReviewDTO();

                review.setFeedbackId(
                        feedback.getId());

                review.setRating(
                        feedback.getRating());

                review.setFeedback(
                        feedback.getFeedback());

                review.setReviewDate(
                        feedback.getCreatedDate());

                Customer customer =
                        customerRepository
                                .findById(
                                        feedback.getCustomerId())
                                .orElse(null);

                if (customer != null) {

                    String customerName =
                            (customer.getFirstName() == null
                                    ? ""
                                    : customer.getFirstName())
                            + " "
                            + (customer.getLastName() == null
                                    ? ""
                                    : customer.getLastName());

                    review.setCustomerName(
                            customerName.trim());
                }

                reviewList.add(review);
            }

            ProviderRatingResponseDTO dto =
                    new ProviderRatingResponseDTO();

            dto.setProviderId(
                    providerId);

            dto.setServiceId(
                    serviceId);

            dto.setAverageRating(
                    Math.round(
                            averageRating * 10.0) / 10.0);

            dto.setTotalReviews(
                    feedbacks.size());

            dto.setReviews(
                    reviewList);

            response.setStatus(true);
            response.setMessage(
                    "Ratings fetched successfully");

            response.setObject(dto);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(false);
            response.setMessage(
                    "Something went wrong");

            return response;
        }
    }
    
    @Override
    public ResponseObject getProfile() {

        ResponseObject response = new ResponseObject();

        try {

            // ============================
            // LOGGED IN USER
            // ============================

            User userDetails = SUPUtil.getUserDetail();

            if (userDetails == null) {

                response.setStatus(false);
                response.setMessage("User not logged in");

                return response;
            }

            Users user =
                    userRepository.findByUsername(
                            userDetails.getUsername());

            if (user == null) {

                response.setStatus(false);
                response.setMessage("User not found");

                return response;
            }

            // ============================
            // SERVICE PROVIDER
            // ============================

            ServiceProvider provider =
                    serviceProviderRepository
                            .findByUserId(user.getId());

            if (provider == null) {

                response.setStatus(false);
                response.setMessage("Service Provider not found");

                return response;
            }

            // ============================
            // SAMAGRA DETAILS
            // ============================

            ServiceProviderSamagra samagra =
                    samagraRepository
                            .findByServiceProviderId(
                                    provider.getId())
                            .orElse(null);
            
       

            // ============================
            // RESPONSE DTO
            // ============================

            ServiceProviderRequestBean dto =
                    new ServiceProviderRequestBean();

            // BASIC DETAILS

            dto.setMobileNo(
                    provider.getMobileNo());

            dto.setBeneficiary(
                    provider.getBeneficiary());

            dto.setShgMemberCode(
                    provider.getShgMemberCode());

            dto.setIsShg(
                    provider.getIsShg());

            // PRESENT ADDRESS

            dto.setPincode(
                    provider.getPincode());

            dto.setPostOfficeName(
                    provider.getPostOfficeName());

            dto.setPresentStateId(
                    provider.getPresentStateId());

            dto.setPresentStateName(
                    provider.getPresentStateName());

            dto.setPresentDistrictId(
                    provider.getPresentDistrictId());

            dto.setPresentDistrictName(
                    provider.getPresentDistrictName());

            dto.setFullAddress(
                    provider.getFullAddress());

            // ============================
            // SAMAGRA DTO
            // ============================

            if (samagra != null) {

                SamagraDetailsDto samagraDto =
                        new SamagraDetailsDto();

                samagraDto.setSamagraId(
                        samagra.getSamagraId());

                samagraDto.setFirstName(
                        samagra.getFirstName());

                samagraDto.setMiddleName(
                        samagra.getMiddleName());

                samagraDto.setLastName(
                        samagra.getLastName());

                samagraDto.setGender(
                        samagra.getGender());

                samagraDto.setDob(
                        samagra.getDob());

                samagraDto.setEmailId(
                        samagra.getEmailId());

                samagraDto.setPermanentHomeAddress(
                        samagra.getPermanentHomeAddress());

                samagraDto.setPermanentDistrictName(
                        samagra.getPermanentDistrictName());

                samagraDto.setPermanentPincode(
                        samagra.getPermanentPincode());

                samagraDto.setPermanentStateName(
                        samagra.getPermanentStateName());

                samagraDto.setEducation(
                        samagra.getEducation());

                samagraDto.setIsResident(
                        samagra.getIsResident());

                samagraDto.setEkycStatus(
                        samagra.getEkycStatus());

                dto.setSamagraDetails(
                        samagraDto);
            }
            
         // ============================
         // SERVICES
         // ============================

         List<ServiceProviderServices> providerServices =
        		 serviceRepository
                         .findByServiceProvider_Id(
                                 provider.getId());

         List<ServiceMappingDto> serviceDtos =
                 new ArrayList<>();

         if (providerServices != null &&
                 !providerServices.isEmpty()) {

             List<Long> serviceIds =
                     providerServices.stream()
                             .map(ServiceProviderServices::getServiceId)
                             .toList();

             Map<Long, String> serviceNameMap =
                     serviceMasterRepository
                             .findByIdIn(serviceIds)
                             .stream()
                             .collect(Collectors.toMap(
                                     ServiceMaster::getId,
                                     ServiceMaster::getServiceName
                             ));

             for (ServiceProviderServices service :
                     providerServices) {

                 ServiceMappingDto serviceDto =
                         new ServiceMappingDto();
                 serviceDto.setProviderServiceId(
                	        service.getId());
                 serviceDto.setServiceId(
                         service.getServiceId());

                 serviceDto.setServiceName(
                         serviceNameMap.get(
                                 service.getServiceId()));

                 serviceDto.setCategoryId(
                         service.getCategoryId());

                 serviceDto.setSubcategoryId(
                         service.getSubcategoryId());

                 serviceDto.setServiceDescription(
                         service.getServiceDescription());

                 serviceDto.setServiceCost(
                         service.getServiceCost());

                 serviceDto.setRating(
                         service.getRating());

                 serviceDto.setTotalJobsCompleted(
                         service.getTotalJobsCompleted());

                 serviceDto.setIsEnable(
                         service.getIsEnable());

                 serviceDto.setActivationStartDate(
                         service.getActivationStartDate());

                 serviceDto.setActivationEndDate(
                         service.getActivationEndDate());

                 serviceDtos.add(serviceDto);
             }
         }

         dto.setServices(serviceDtos);

            response.setStatus(true);
            response.setMessage(
                    "Profile fetched successfully");

            response.setObject(dto);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(false);
            response.setMessage(
                    "Something went wrong");

            return response;
        }
    }
    @Override
    @Transactional
    public ResponseObject updateProfile(
            ServiceProviderProfileUpdateRequest request) {

        ResponseObject response = new ResponseObject();

        try {

            // ==========================
            // LOGGED IN USER
            // ==========================

            User userDetails = SUPUtil.getUserDetail();

            if (userDetails == null) {

                response.setStatus(false);
                response.setMessage("User not logged in");

                return response;
            }

            Users user =
                    userRepository.findByUsername(
                            userDetails.getUsername());

            if (user == null) {

                response.setStatus(false);
                response.setMessage("User not found");

                return response;
            }

            // ==========================
            // SERVICE PROVIDER
            // ==========================

            ServiceProvider provider =
                    serviceProviderRepository
                            .findByUserId(user.getId());

            if (provider == null) {

                response.setStatus(false);
                response.setMessage("Service Provider not found");

                return response;
            }

            // ==========================
            // MOBILE VALIDATION
            // ==========================

            String newMobile = request.getMobileNo();

            if (newMobile != null &&
                    !newMobile.trim().isEmpty()) {

                ServiceProvider existingProvider =
                        serviceProviderRepository
                                .findByMobileNo(newMobile);

                if (existingProvider != null
                        && !existingProvider.getId()
                        .equals(provider.getId())) {

                    response.setStatus(false);

                    response.setMessage(
                            "Mobile number already registered with another Service Provider");

                    return response;
                }
            }

            // ==========================
            // VALIDATE ALL SERVICES FIRST
            // ==========================

            if (request.getServices() != null &&
                    !request.getServices().isEmpty()) {

                for (ServiceUpdateDto dto :
                        request.getServices()) {

                    Optional<ServiceProviderServices> optional =
                            serviceRepository
                                    .findByIdAndServiceProvider_Id(
                                            dto.getProviderServiceId(),
                                            provider.getId());

                    if (optional.isEmpty()) {

                        response.setStatus(false);

                        response.setMessage(
                                "You are not authorized to update Service Id : "
                                        + dto.getProviderServiceId());

                        return response;
                    }
                }
            }

            // ==========================
            // UPDATE MOBILE
            // ==========================

            if (newMobile != null &&
                    !newMobile.trim().isEmpty()) {

                provider.setMobileNo(newMobile);

                user.setMobileNo(newMobile);

                // username = mobile number

                user.setUsername(newMobile);
            }

            // ==========================
            // UPDATE ADDRESS
            // ==========================

            provider.setPincode(
                    request.getPincode());

            provider.setPostOfficeName(
                    request.getPostOfficeName());

            provider.setPresentStateId(
                    request.getPresentStateId());

            provider.setPresentStateName(
                    request.getPresentStateName());

            provider.setPresentDistrictId(
                    request.getPresentDistrictId());

            provider.setPresentDistrictName(
                    request.getPresentDistrictName());

            provider.setModifiedBy(
                    user.getUsername());

            // ==========================
            // SAVE USER & PROVIDER
            // ==========================

            userRepository.save(user);

            serviceProviderRepository.save(provider);

            // ==========================
            // UPDATE SERVICES
            // ==========================

            if (request.getServices() != null &&
                    !request.getServices().isEmpty()) {

                for (ServiceUpdateDto dto :
                        request.getServices()) {

                    ServiceProviderServices service =
                            serviceRepository
                                    .findByIdAndServiceProvider_Id(
                                            dto.getProviderServiceId(),
                                            provider.getId())
                                    .get();

                    service.setServiceDescription(
                            dto.getServiceDescription());

                    service.setServiceCost(
                            dto.getServiceCost());

                    serviceRepository.save(service);
                }
            }

            response.setStatus(true);

            response.setMessage(
                    "Profile updated successfully");

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(false);

            response.setMessage(
                    "Something went wrong");

            return response;
        }
    }
}

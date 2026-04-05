package com.mapit.sup.service.impl;

import com.mapit.sup.bean.ResponseObject;
import com.mapit.sup.bean.ServiceProviderRequestBean;
import com.mapit.sup.bean.UserBean;
import com.mapit.sup.constants.Constants;
import com.mapit.sup.dto.ShgDetailsResponseDto;
import com.mapit.sup.dto.VerifyShgResponseDto;
import com.mapit.sup.entity.ServiceProvider;
import com.mapit.sup.entity.SrlmShgMember;
import com.mapit.sup.entity.Users;
import com.mapit.sup.repository.ServiceProviderRepository;
import com.mapit.sup.repository.SrlmShgMemberRepository;
import com.mapit.sup.service.SrlmOnWheelsService;
import com.mapit.sup.service.UserService;
import com.mapit.sup.trade.entity.FinancialYear;
import com.mapit.sup.trade.repository.FinancialYearRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Date;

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


    @Transactional(rollbackFor = Exception.class)
    @Override
    public ResponseObject registerServiceProvider(ServiceProviderRequestBean bean) {

        ResponseObject responseObject =new ResponseObject();


            try {

                //check if user already exists.
                if (userService.findByUserName(bean.getUsername()) != null) {
                    responseObject.setFlag(false);
                    responseObject.setStatus(false);
                    responseObject.setMessage("User already exists with username : "+ bean.getUsername());
                    return responseObject;
                }

                //check for duplicate mobile number
                boolean exists = serviceProviderRepository.existsByMobileNo(bean.getMobileNo());

                if (exists) {

                    responseObject.setFlag(false);
                    responseObject.setStatus(false);
                    responseObject.setMessage("Mobile number already registered");

                    return responseObject;
                }


                ServiceProvider serviceProvider = new ServiceProvider();

                // BASIC INFO
                serviceProvider.setFirstName(bean.getFirstName());
                serviceProvider.setLastName(bean.getLastName());
                serviceProvider.setMobileNo(bean.getMobileNo());
                serviceProvider.setEmailId(bean.getEmailId());
                serviceProvider.setGender(bean.getGender());
                serviceProvider.setDob(bean.getDob());

                // DEMOGRAPHY
                serviceProvider.setDistrictDemographyId(bean.getDistrictDemographyId());
                serviceProvider.setStateDemographyId(bean.getStateDemographyId());

                //  SERVICE DETAILS
                serviceProvider.setServiceName(bean.getServiceName());
                serviceProvider.setServiceDescription(bean.getDescription());
                serviceProvider.setServiceCost(bean.getCost());
                serviceProvider.setGstPercent(bean.getGst());

                //  SHG DETAILS
                serviceProvider.setShg(bean.getShg());
                serviceProvider.setShgMemberCode(bean.getShgMemberCode());
                serviceProvider.setBeneficiary(bean.getBeneficiary());

                // ADDRESS
                serviceProvider.setPincode(bean.getPincode());
                serviceProvider.setPostOfficeName(bean.getPostOfficeName());
                serviceProvider.setPresentStateId(bean.getPresentStateId());
                serviceProvider.setPresentStateName(bean.getPresentStateName());
                serviceProvider.setPresentDistrictId(bean.getPresentDistrictId());
                serviceProvider.setPresentDistrictName(bean.getPresentDistrictName());
                serviceProvider.setFullAddress(bean.getFullAddress());

                //  DEFAULT VALUES
                serviceProvider.setStatus("ACTIVE");
                serviceProvider.setMobileVerified(true);
                serviceProvider.setEmailVerified(false);
                serviceProvider.setAvailable(true);
                serviceProvider.setApproved(false);
                serviceProvider.setCreatedBy("SYSTEM");

                //  OPTIONAL (if needed later)
                serviceProvider.setRating(0.0);
                serviceProvider.setTotalJobsCompleted(0);

                LocalDate td = LocalDate.now();
                Date currentDate = java.sql.Date.valueOf(td); // convert LocalDate to java.sql.Date

                FinancialYear currentFy = financialYearRepository.findByDate(currentDate);
                if (currentFy == null) {
                    throw new RuntimeException("No financial year found for current date: " + td);
                }

                serviceProvider.setFinancialYear(currentFy);

                // Create linked User
                if (userService.findByUserName(bean.getUsername()) == null) {
                    UserBean userBean = new UserBean();
                    userBean.setUsername(bean.getUsername());
                    userBean.setName(bean.getFirstName() + " " + bean.getLastName());
                    userBean.setMobileNo(bean.getMobileNo());
                    userBean.setEmailId(bean.getEmailId());
                    userBean.setPassword(bean.getPassword());
                    userBean.setStatus(Constants.STATUS_ACTIVE);

                    Users user = userService.addServiceProvider(userBean);
                    serviceProvider.setUserId(user.getId());
                }


                // SAVE
                serviceProviderRepository.save(serviceProvider);

                responseObject.setStatus(true);
                responseObject.setMessage("Your registration has been successfully completed, Please login.");
                responseObject.setSuccessMessage("Your registration has been successfully completed, Please login.");
                responseObject.setFlag(true);

        }catch (Exception e){

                System.err.println(e.getMessage());

                responseObject.setStatus(false);
                responseObject.setMessage("Error while registering service provider");
                responseObject.setFlag(false);
                responseObject.setErrorMessage("Error while registering service provider");

            }

        return responseObject;

    }

    @Override
    public VerifyShgResponseDto verifyShg(String memberCode) {

        SrlmShgMember existing = srlmShgMemberRepository.findByShgMemberCode(memberCode);

        VerifyShgResponseDto res=new VerifyShgResponseDto();

        if(existing==null){
            res.setIsShgMember(false);
            res.setMessage("User is not Shg Member .");
            res.setShgData(null);
            return res;
        }

        res.setIsShgMember(true);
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


}

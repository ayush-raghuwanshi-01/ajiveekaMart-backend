package com.mapit.sup.controller;


import com.mapit.sup.bean.ResponseObject;
import com.mapit.sup.bean.ServiceProviderRequestBean;
import com.mapit.sup.dto.VerifyShgResponseDto;
import com.mapit.sup.exception.SUPBusinessException;
import com.mapit.sup.repository.ServiceProviderRepository;
import com.mapit.sup.service.CommonService;
import com.mapit.sup.service.SrlmOnWheelsService;
import com.mapit.sup.trade.bean.CustomerBean;
import com.mapit.sup.trade.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/srlm-on-wheels")
public class SrlmOnWheelsController {

    @Autowired
    CommonService commonService;

    @Autowired
    SrlmOnWheelsService srlmOnWheelsService;

    @Autowired
    ServiceProviderRepository serviceProviderRepository;

    @PostMapping("/registerServiceProvider")
    public ResponseObject registerServiceProvider(@RequestBody ServiceProviderRequestBean serviceProviderRequestBean){

            ResponseObject responseObject =srlmOnWheelsService.registerServiceProvider(serviceProviderRequestBean);

            return responseObject;

    }

    @GetMapping("/verifyShg")
    public ResponseEntity<VerifyShgResponseDto> verifyShg(@RequestParam String memberCode){

        try{
            System.out.println(memberCode);

            VerifyShgResponseDto res= srlmOnWheelsService.verifyShg(memberCode);

            if (res.getIsShgMember()){
               return ResponseEntity.ok(res);
            }

            else  //not shg member
                return ResponseEntity.status(404).body(res);


        }catch (Exception e){
            VerifyShgResponseDto errorRes =new VerifyShgResponseDto();
            errorRes.setMessage("something went wrong");
            System.out.println(e.getMessage());
            return ResponseEntity.status(500).body(errorRes);
        }

    }

    @PostMapping("/sendOtp")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> sendOtp(@RequestBody Map<String, String> request) {

        Map<String, Object> response = new HashMap<>();

        try {
            String mobileNo = request.get("mobile");
            if (mobileNo == null || mobileNo.trim().isEmpty()) {
                response.put("flag", false);
                response.put("errorMessage", "Mobile number is required.");
                response.put("successMessage", "");
                response.put("status", false);
                response.put("message", "Mobile number is required.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            //check if mobile is already registered in service provider tablle.

            Boolean isExist = serviceProviderRepository.existsByMobileNo(mobileNo);

            if (isExist){
                response.put("flag",true);  // indicates "exists"
                response.put("errorMessage", "This mobile number is already registered.");
                response.put("successMessage", "");
                response.put("status", false);
                response.put("message", "This mobile number is already registered.");
                return ResponseEntity.ok(response);
            }

            //  Check if mobile is already registered
//            CustomerBean existingCustomer = customerService.findByMobileNo(mobileNo);
//            if (existingCustomer != null && existingCustomer.getIsMobileFound()) {
//                response.put("flag", true); // indicates "exists"
//                response.put("errorMessage", "This mobile number is already registered.");
//                response.put("successMessage", "");
//                response.put("status", false);
//                response.put("message", "This mobile number is already registered.");
//                return ResponseEntity.ok(response);
//            }

            //  If mobile not registered, generate and send OTP
            //commonService.generateAndSendOTPMobileNumber(mobileNo);
            String otp=commonService.generateAndSendOTPMobileNumber(mobileNo);

            response.put("flag", false); // indicates "not exists"
            response.put("successMessage", "OTP sent successfully.");
            response.put("errorMessage", "");
            response.put("status", true);
            response.put("message", "OTP sent successfully.");
            response.put("otp", otp);
            return ResponseEntity.ok(response);

        } catch (SUPBusinessException e) {
            response.put("flag", false);
            response.put("errorMessage", e.getMessage());
            response.put("successMessage", "");

            response.put("status", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

        } catch (Exception ex) {
            response.put("flag", false);
            response.put("errorMessage", "Something went wrong");
            response.put("successMessage", "");
            response.put("status", false);
            response.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }


}

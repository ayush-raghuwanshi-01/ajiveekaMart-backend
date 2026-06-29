package com.mapit.sup.srlmOnWheels.controller;

import com.mapit.sup.srlmOnWheels.dto.ServiceRequestResponseDto;
import com.mapit.sup.srlmOnWheels.service.ServiceRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/srlm-on-wheels")
public class ServiceRequestController {

    @Autowired
    ServiceRequestService serviceRequestService ;

//    // tanay old api 
//    @GetMapping("/getServiceRequests")
//    public List<ServiceRequestResponseDto> getServiceRequests(@RequestParam(required = false) Long serviceId ,
//                                                              @RequestParam(required = false) Long pincode){
//
//        List<ServiceRequestResponseDto> resList =new ArrayList<>();
//
//        if(serviceId==null || pincode==null){
//
//            ServiceRequestResponseDto res =new ServiceRequestResponseDto();
//             res.setMessage("serviceId and pincode is required");
//             resList.add(res);
//             return  resList;
//        }
//
//         resList = serviceRequestService.getServiceRequest(serviceId,pincode);
//
//            return resList;
//
//    }
}

package com.mapit.sup.srlmOnWheels.serviceImpl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mapit.sup.srlmOnWheels.constants.AssignmentStatus;
//import com.mapit.sup.srlmOnWheels.dto.ServiceRequestAssignmentDto;
import com.mapit.sup.srlmOnWheels.entity.ServiceRequest;
import com.mapit.sup.srlmOnWheels.entity.ServiceRequestAssignment;
import com.mapit.sup.srlmOnWheels.repository.ServiceProviderRepository;
import com.mapit.sup.srlmOnWheels.repository.ServiceRequestAssignmentRepository;
import com.mapit.sup.srlmOnWheels.repository.ServiceRequestRepository;
import com.mapit.sup.srlmOnWheels.service.ServiceRequestAssignmentService;
import com.mapit.sup.srlmOnWheels.util.VerificationCodeGenerator;

import jakarta.transaction.Transactional;

@Service
public class ServiceRequestAssignmentServiceImpl implements ServiceRequestAssignmentService {

//    private static final SecureRandom RANDOM = new SecureRandom();

//    @Autowired
//    ServiceRequestAssignmentRepository serviceRequestAssignmentRepository;
//
//    @Autowired
//    ServiceRequestRepository serviceRequestRepository;
//
//    @Autowired
//    ServiceProviderRepository serviceProviderRepository;
//
//
//    @Override
//    @Transactional
//    public ServiceRequestAssignmentDto respondToRequest(ServiceRequestAssignmentDto dto) {
//
//        ServiceRequestAssignmentDto res =new ServiceRequestAssignmentDto();
//
//
//        // Validate required fields
//        if (dto.getRequestId() == null || dto.getProviderId() == null || dto.getStatus() == null) {
//            res.setMessage("requestId, providerId, and status are required.");
//            return res;
//        }
//
//        String status =dto.getStatus().toUpperCase();
//
//        if(!AssignmentStatus.isValid(status)) {
//            res.setMessage("Wrong status . please enter valid status");
//            return res;
//        }
//
//        Long requestId =dto.getRequestId();
//        Long providerId = dto.getProviderId();
//
//
//
//        if (!serviceRequestRepository.existsById(requestId)){
//            res.setMessage("Invalid ServiceId .No such request exist");
//            return res;
//        }
//
//
//        if (!serviceProviderRepository.existsById(providerId)) {
//            res.setMessage("Invalid providerId. Provider does not exist.");
//            return res;
//        }
//
//
////        if (serviceRequestAssignmentRepository
////                .existsByRequestIdAndProviderId(requestId, providerId)) {
////            res.setMessage("You have already responded to this request.");
////            return res;
////        }
//
//        if (AssignmentStatus.ACCEPTED.equals(status) &&
//                serviceRequestAssignmentRepository
//                        .existsByRequestIdAndStatus(requestId, AssignmentStatus.ACCEPTED)) {
//            res.setMessage("This request has already been accepted.");
//            return res;
//        }
//
//        ServiceRequestAssignment assignment = new ServiceRequestAssignment();
//
//
//        assignment.setRequestId(requestId);
//        assignment.setProviderId(providerId);
//        assignment.setStatus(status);
//        assignment.setRemarks(dto.getRemarks());
//        assignment.setResponseDate(LocalDateTime.now());
//
//
//        if(AssignmentStatus.ACCEPTED.equals(status)){
//            String verificationCode = VerificationCodeGenerator.generate4DigitCode();
//            assignment.setVerificationCode(verificationCode);
//            res.setVerificationCode(verificationCode);
//        }else {
//            assignment.setVerificationCode(null);
//        }
//
//
//            ServiceRequest serviceRequest =serviceRequestRepository.findById(requestId).orElse(null);
//
//            serviceRequest.setStatus(status);
//            serviceRequestRepository.save(serviceRequest);
//
//
//
//        serviceRequestAssignmentRepository.save(assignment);
//
//        res.setRequestId(requestId);
//        res.setProviderId(providerId);
//        res.setStatus(status);
//       // res.setRemarks();
//        res.setMessage("Request Status Updated");
//
//        return res;
//    }


    //----------------------------------------------HELPER --------------------------------------------------


}

package com.mapit.sup.srlmOnWheels.controller;

//import com.mapit.sup.srlmOnWheels.dto.ServiceRequestAssignmentDto;
import com.mapit.sup.srlmOnWheels.service.ServiceRequestAssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/srlm-on-wheels/assignment")
public class ServiceRequestAssignmentController {

//    @Autowired
//    private ServiceRequestAssignmentService assignmentService;

	// tanay old api 
//    @PostMapping("/respond")
//    public ServiceRequestAssignmentDto respondToRequest(@RequestBody ServiceRequestAssignmentDto dto) {
//        return assignmentService.respondToRequest(dto);
//    }
}

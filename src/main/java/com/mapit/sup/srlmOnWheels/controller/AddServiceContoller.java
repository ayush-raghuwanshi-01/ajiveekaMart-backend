package com.mapit.sup.srlmOnWheels.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.bean.ResponseObject;
import com.mapit.sup.srlmOnWheels.dto.AddServiceDto;
import com.mapit.sup.srlmOnWheels.dto.ServiceDetailsDto;
import com.mapit.sup.srlmOnWheels.entity.ServiceCategoryMaster;
import com.mapit.sup.srlmOnWheels.service.ServiceRequestService;
import com.mapit.sup.trade.exception.ResourceNotFoundException;

@RestController
@RequestMapping("")
public class AddServiceContoller {

    @Autowired
    ServiceRequestService serviceRequestService;

    @PostMapping("/addService")
    public ResponseEntity<AddServiceDto> addService(@RequestBody AddServiceDto dto){
    	
        AddServiceDto res= serviceRequestService.addService(dto);

        if (!Boolean.TRUE.equals(res.getFlag())){
           return ResponseEntity.badRequest().body(res);
        }

       return ResponseEntity.ok(res);


    }

    @GetMapping("/getServiceCategoriesWithChild")
    public List<ServiceCategoryMaster> getCategoriesWithChild(){
        return serviceRequestService.getCategoriesWithChild();
    }

    @GetMapping("/getServiceDetails")
    public List<ServiceDetailsDto> getServiceDetails(){

        List<ServiceDetailsDto> res=serviceRequestService.getServiceDetails();

        if (res==null||res.isEmpty() ){
            throw new ResourceNotFoundException("Data not found");
        }

        return res;
    }
    
    @GetMapping("/getAllServices")
    public Page<ServiceDetailsDto> getAllServices(

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,

            @RequestParam(required = false) String search,

            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long subCategoryId
    ) {

        return serviceRequestService.getAllServices(
                page,
                size,
                sortBy,
                sortDir,
                search,
                categoryId,
                subCategoryId
        );
    }

    
    @GetMapping("/timeSlots")
    public ResponseObject getTimeSlots() {

        return serviceRequestService.getTimeSlots();
    }
}

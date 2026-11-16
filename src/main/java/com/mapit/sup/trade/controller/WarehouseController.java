package com.mapit.sup.trade.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.service.OfficeService;
import com.mapit.sup.trade.dto.OfficeDropdownDto;
import com.mapit.sup.trade.dto.WarehouseRequestDto;
import com.mapit.sup.trade.entity.Warehouse;
import com.mapit.sup.trade.service.WarehouseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/warehouse")
public class WarehouseController {

    @Autowired
    WarehouseService warehouseService;

    @Autowired
    OfficeService officeService;

    @PostMapping("/add")
    public ResponseEntity<?> addWarehouse(@Valid @RequestBody WarehouseRequestDto warehouseRequestDto){

        Warehouse warehouse=warehouseService.addWarehouse( warehouseRequestDto);
        return ResponseEntity.status(HttpStatus.OK).body(warehouse);
    }


    @GetMapping ("/getOffices")  // office in dropdown
    public List<OfficeDropdownDto> getOffice(){
        return officeService.getOfficeByOfficeTypeId();
    }


}

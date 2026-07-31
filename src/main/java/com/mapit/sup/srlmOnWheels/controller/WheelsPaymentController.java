package com.mapit.sup.srlmOnWheels.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.srlmOnWheels.dto.UniPayIWheelsInitiateResponse;
import com.mapit.sup.srlmOnWheels.service.UnipayWheelsPaymentService;
import com.mapit.sup.trade.dto.UniPayInitiateResponse;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/srlm-on-wheels/unipay")
public class WheelsPaymentController {

    private static final Logger log = LoggerFactory.getLogger(WheelsPaymentController.class);

    @Autowired
    private UnipayWheelsPaymentService wheelsPaymentService;

    //  API for Front-end to initiate Payment
 // API for Front-end to initiate Payment
    @PostMapping("/initiate/{spServiceId}")
    @ResponseBody
    public ResponseEntity<UniPayIWheelsInitiateResponse> initiateByPath(
            @PathVariable("spServiceId") Long spServiceId,
            HttpServletRequest request) throws Exception {

        log.info("WHEELS UNIPAY initiate called: spServiceId={}", spServiceId);
        
        String createdBy = "SP_SYSTEM";
        UniPayIWheelsInitiateResponse resp = wheelsPaymentService.initiatePayment(spServiceId, createdBy, request);

        return ResponseEntity.ok(resp);
    }
}
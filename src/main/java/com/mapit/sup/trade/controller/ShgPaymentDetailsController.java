package com.mapit.sup.trade.controller;


import com.mapit.sup.trade.dto.CreateSanctionOrderResponse;
import com.mapit.sup.trade.dto.ShgPaymentDetailsReportDto;
import com.mapit.sup.trade.service.ShgPaymentDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/shgPaymentDetails")
public class ShgPaymentDetailsController {


    private final ShgPaymentDetailsService shgPaymentDetailsService;

    public ShgPaymentDetailsController(ShgPaymentDetailsService shgPaymentDetailsService) {
        this.shgPaymentDetailsService = shgPaymentDetailsService;
    }

    @GetMapping("/getShgMembersPaymentDetails")
    public ResponseEntity<?> getShgPaymentDetailsReport(){

        try{
            List<ShgPaymentDetailsReportDto> reportList =shgPaymentDetailsService.getShgPaymentDetailsReport();

            if (reportList ==null || reportList.isEmpty()){
                return ResponseEntity.ok(reportList);
            }
            return ResponseEntity.ok(reportList);

        }catch (DataAccessException e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);

        }catch (IllegalArgumentException | ClassCastException e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);

        }catch (Exception e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/getShgPaymentDetailsByOrderItemId")
    public ResponseEntity<?> getShgPaymentDetailsByOrderItemId(@RequestParam(required = false) List<Long> orderItemIds){

        if(orderItemIds == null || orderItemIds.isEmpty()){
            return ResponseEntity.badRequest().body("orderItemIds required");
        }


        System.out.println(orderItemIds + " :" + orderItemIds.getClass());
      try {
          List<ShgPaymentDetailsReportDto> result = shgPaymentDetailsService.getShgPaymentDetailsByOrderItemId(orderItemIds);
          return ResponseEntity.ok(result);
        }catch (Exception e){
          return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
      }
    }

    @PostMapping("/createSanctionOrder")
    public ResponseEntity<?> createSanctionOrder(@RequestParam(required = false) List<Long> orderItemIds){

        System.out.println("create Sanction controller");

        if (orderItemIds == null || orderItemIds.isEmpty()){
            return ResponseEntity.badRequest().body("No record Selected");
        }

        try {
            CreateSanctionOrderResponse result =shgPaymentDetailsService.createSanctionOrder(orderItemIds);
            if (result.isSuccess()){
                return ResponseEntity.ok(result);
            }
                return  ResponseEntity.internalServerError().body(result);
        }catch (Exception e){
            return  new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}

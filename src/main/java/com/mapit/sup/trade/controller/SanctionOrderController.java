package com.mapit.sup.trade.controller;

import com.mapit.sup.trade.dto.SanctionOrderDetailsDto;

import com.mapit.sup.trade.entity.SanctionOrderMemberDetail;
import com.mapit.sup.trade.service.SanctionOrderSerivce;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sanctionOrder")
public class SanctionOrderController {

   // private User user;

    @Autowired
    SanctionOrderSerivce sanctionOrderSerivce;

    @GetMapping("/getSanctionOrders")
    public ResponseEntity<List<SanctionOrderDetailsDto>> getSanctionOrders(){

//        user= SUPUtil.getUserDetail();
//
//
//        if (!user.getUsername().equals("srlm_mp")){
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
//        }

        return ResponseEntity.ok(sanctionOrderSerivce.getSanctionOrders());

    }

    @GetMapping("/getSanctionOrderMemberDetailBySONumber")  //SO->Sanction Order
    public ResponseEntity<List<SanctionOrderMemberDetail>> getSanctionOrderMemberDetailBySONumber(
            @RequestParam(required = false ,name = "sanctionOrderNumber") Integer soNo){

        if (soNo==null){
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(sanctionOrderSerivce.getSanctionOrderMemberDetailBySONumber(soNo));

    }

}

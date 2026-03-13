package com.mapit.sup.trade.controller;

import org.springframework.http.HttpHeaders;

import com.mapit.sup.trade.dto.ReceiptRequestDto;
import com.mapit.sup.trade.dto.ReceiptResponseDto;

import com.mapit.sup.trade.service.ReceiptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



import java.util.List;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;





@RestController
@RequestMapping("/api/receipt")
public class ReceiptController {

    @Autowired
    private ReceiptService receiptService;

    @PostMapping("/addReceipt")
    public List<ReceiptResponseDto> addReceipt(@RequestBody ReceiptRequestDto receiptRequestDto){

        return  receiptService.addReceipt(receiptRequestDto);
    }

    @ResponseBody
    @GetMapping("/getAllReceipt")
    public List<ReceiptResponseDto> getAllReceipt(){

        return receiptService.getAllReceiptReport();
    }

    @GetMapping("/getReceipt/{receiptNo}")
    public List<ReceiptResponseDto> getReceiptByReceiptNo(@PathVariable Long receiptNo){
        return receiptService.getReceiptByReceiptNo(receiptNo);
    }

//    @GetMapping("/pdf/{receiptNo}")
//    public ResponseEntity<byte[]> downloadReceiptPdf(
//            @PathVariable Long receiptNo) {
//
//        byte[] pdf = receiptService.generateReceiptPdf(receiptNo);
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_PDF);
//        headers.add("Content-Disposition",
//                "inline; filename=receipt.pdf");
//
//
//        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
//    }


}

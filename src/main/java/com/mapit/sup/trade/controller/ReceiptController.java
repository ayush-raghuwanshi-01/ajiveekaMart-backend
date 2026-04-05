package com.mapit.sup.trade.controller;

import com.mapit.sup.bean.ProfileBean;
import com.mapit.sup.service.CommonService;
import com.mapit.sup.trade.repository.WarehouseRepository;
import com.mapit.sup.util.SUPUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;

import com.mapit.sup.trade.dto.ReceiptRequestDto;
import com.mapit.sup.trade.dto.ReceiptResponseDto;

import com.mapit.sup.trade.service.ReceiptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;



import java.util.List;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;





@RestController
@RequestMapping("/api/receipt")
public class ReceiptController {

    private static final Logger logger = LoggerFactory.getLogger(ReceiptController.class);

    private static final String ROLE_WAREHOUSE="ROLE_WAREHOUSE";

    @Autowired
    private ReceiptService receiptService;

    @Autowired
    private CommonService commonService;

    @Autowired
    private WarehouseRepository warehouseRepository;

    private User user ;

    @PostMapping("/addReceipt")
    public List<ReceiptResponseDto> addReceipt(@RequestBody ReceiptRequestDto receiptRequestDto){

        return  receiptService.addReceipt(receiptRequestDto);
    }

    @ResponseBody
    @GetMapping("/getAllReceipt")
    public List<ReceiptResponseDto> getAllReceipt(HttpServletRequest request){

        user= SUPUtil.getUserDetail();


        Long warehouseId=null;
        Boolean isWarehouseUser=false;

        if(user!=null){
            try{
                ProfileBean profileBean = commonService.getLoggedInUserDetails(user,request);
                String role =profileBean.getUser().getRole().getRoleCode();
                if(ROLE_WAREHOUSE.equals(role)){
                    isWarehouseUser=true;
                    Long officeId = profileBean.getOffice().getOfficeId();
                    warehouseId =warehouseRepository.findWarehouseIdbyOfficeId(officeId);

                    if (warehouseId ==null){
                        throw new RuntimeException("Warehouse not mapped to this office");
                    }

                    logger.info("Warehouse id is: {}", warehouseId);
                }

            }catch (Exception e){
                logger.warn("Could not resolve user profile, proceeding as guest: {}", e.getMessage());
            }
        }
        else {
            logger.info("No authenticated user — returning full inventory");
        }

        return receiptService.getAllReceiptReport(warehouseId ,isWarehouseUser);
    }

    @GetMapping("/getReceipt/{receiptNo}")
    public List<ReceiptResponseDto> getReceiptByReceiptNo(@PathVariable Long receiptNo){
        return receiptService.getReceiptByReceiptNo(receiptNo);
    }

    @GetMapping("/getReceipt")  //psmId->ProductSupplierMappingID
    public List<ReceiptResponseDto>getReceiptByPsmId(@RequestParam Long psmId , @RequestParam Long warehouseId ){

        return  receiptService.getReceiptByPsmId(psmId,warehouseId);

    }




}

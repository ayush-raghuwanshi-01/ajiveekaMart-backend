package com.mapit.sup.trade.service;

import com.mapit.sup.trade.dto.ReceiptRequestDto;
import com.mapit.sup.trade.dto.ReceiptResponseDto;
import com.mapit.sup.trade.entity.Receipt;

import java.util.List;

public interface ReceiptService {

     List<ReceiptResponseDto> addReceipt(ReceiptRequestDto receiptRequestDto);

     List<ReceiptResponseDto> getAllReceiptReport(Long warehouseId , Boolean isWarehouseUser);

     List<ReceiptResponseDto> getReceiptByReceiptNo(Long receiptNo);

     List<ReceiptResponseDto> getReceiptByPsmId(Long psmId ,Long warehouseId);

//     byte[] generateReceiptPdf(Long receiptNo);

}

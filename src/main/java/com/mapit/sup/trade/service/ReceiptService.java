package com.mapit.sup.trade.service;

import com.mapit.sup.trade.dto.ReceiptRequestDto;
import com.mapit.sup.trade.dto.ReceiptResponseDto;
import com.mapit.sup.trade.entity.Receipt;

import java.util.List;

public interface ReceiptService {

     List<ReceiptResponseDto> addReceipt(ReceiptRequestDto receiptRequestDto);

     List<ReceiptResponseDto> getAllReceiptReport();

     List<ReceiptResponseDto> getReceiptByReceiptNo(Long receiptNo);

//     byte[] generateReceiptPdf(Long receiptNo);

}

package com.mapit.sup.trade.service;



import com.mapit.sup.trade.dto.CreateSanctionOrderResponse;
import com.mapit.sup.trade.dto.ShgPaymentDetailsReportDto;

import java.util.List;

public interface ShgPaymentDetailsService {

    List<ShgPaymentDetailsReportDto> getShgPaymentDetailsReport();

    List<ShgPaymentDetailsReportDto> getShgPaymentDetailsByOrderItemId(List<Long> orderItemIds);

    CreateSanctionOrderResponse createSanctionOrder(List<Long> orderItemIds);


//    List<ShgMemberPaymentDto> getShgMemberDetailsByShgMemberCode(String memberCode);
}

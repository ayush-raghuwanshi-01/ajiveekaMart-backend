package com.mapit.sup.trade.service;


import com.mapit.sup.trade.dto.SanctionOrderDetailsDto;
import com.mapit.sup.trade.entity.SanctionOrderMemberDetail;

import java.util.List;

public interface SanctionOrderSerivce {

    List<SanctionOrderDetailsDto> getSanctionOrders();

    List<SanctionOrderMemberDetail> getSanctionOrderMemberDetailBySONumber(Integer soNo);
}

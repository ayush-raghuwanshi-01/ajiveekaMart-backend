package com.mapit.sup.trade.serviceimpl;

import com.mapit.sup.trade.dto.SanctionOrderDetailsDto;
import com.mapit.sup.trade.entity.SanctionOrderMemberDetail;
import com.mapit.sup.trade.repository.SanctionOrderMemberDetailRepository;
import com.mapit.sup.trade.service.SanctionOrderSerivce;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class SanctionOrderSerivceImpl implements SanctionOrderSerivce {



    @Autowired
    SanctionOrderMemberDetailRepository sanctionOrderMemberDetailRepository;

    @Override
    public List<SanctionOrderDetailsDto> getSanctionOrders() {

        List<SanctionOrderDetailsDto> result =sanctionOrderMemberDetailRepository.getSanctionOrderSummary();

           result.sort(Comparator.comparing(SanctionOrderDetailsDto::getDateCreated).reversed());
           return result;
    }

    @Override
    public List<SanctionOrderMemberDetail> getSanctionOrderMemberDetailBySONumber(Integer soNo) {

        List<SanctionOrderMemberDetail> result
                = sanctionOrderMemberDetailRepository.findBySanctionOrderNumber(soNo);

        return result;
    }


}

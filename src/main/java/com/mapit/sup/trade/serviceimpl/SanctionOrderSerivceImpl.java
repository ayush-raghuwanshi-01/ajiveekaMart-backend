package com.mapit.sup.trade.serviceimpl;

import com.mapit.sup.trade.dto.SanctionOrderDetailsDto;
import com.mapit.sup.trade.entity.SanctionOrderMaster;
import com.mapit.sup.trade.entity.SanctionOrderMemberDetail;
import com.mapit.sup.trade.repository.SanctionOrderMasterRepository;
import com.mapit.sup.trade.repository.SanctionOrderMemberDetailRepository;
import com.mapit.sup.trade.service.SanctionOrderSerivce;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SanctionOrderSerivceImpl implements SanctionOrderSerivce {

    private final SanctionOrderMasterRepository sanctionOrderMasterRepository;
    private final SanctionOrderMemberDetailRepository sanctionOrderMemberDetailRepository;

    public SanctionOrderSerivceImpl(SanctionOrderMasterRepository sanctionOrderMasterRepository,
                                    SanctionOrderMemberDetailRepository sanctionOrderMemberDetailRepository) {
        this.sanctionOrderMasterRepository = sanctionOrderMasterRepository;
        this.sanctionOrderMemberDetailRepository = sanctionOrderMemberDetailRepository;
    }

    @Override
    public List<SanctionOrderDetailsDto> getSanctionOrders() {
        return sanctionOrderMasterRepository.findAll().stream()
                .sorted(Comparator.comparing(SanctionOrderMaster::getCreatedAt).reversed())
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<SanctionOrderMemberDetail> getSanctionOrderMemberDetailBySONumber(Long soNo) {
        return sanctionOrderMemberDetailRepository.findBySanctionOrderNumberOrderByIdAsc(soNo);
    }

    private SanctionOrderDetailsDto mapToDto(SanctionOrderMaster entity) {
        return new SanctionOrderDetailsDto(
                entity.getSanctionOrderNumber(),
                entity.getTotalOrderItems(),
                entity.getTotalBeneficiaries(),
                entity.getTotalAmount(),
                entity.getLocalStatus(),
                entity.getPushStatus(),
                entity.getPaymentStatus(),
                entity.getCreatedBy(),
                entity.getCreatedAt()
        );
    }
}

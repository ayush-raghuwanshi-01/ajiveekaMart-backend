package com.mapit.sup.trade.repository;

import com.mapit.sup.trade.dto.SanctionOrderDetailsDto;
import com.mapit.sup.trade.entity.SanctionOrderMemberDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SanctionOrderMemberDetailRepository extends JpaRepository<SanctionOrderMemberDetail,Long> {


    List<SanctionOrderMemberDetail>findBySanctionOrderNumber(Integer soNo);


    @Query("""
            SELECT new com.mapit.sup.trade.dto.SanctionOrderDetailsDto(
                s.sanctionOrderNumber,
                COUNT(s.id),
                SUM(s.individualAmount),
                MIN(s.dateCreated)
            )
            FROM SanctionOrderMemberDetail s
            GROUP BY s.sanctionOrderNumber
            """)
    List<SanctionOrderDetailsDto> getSanctionOrderSummary();


}

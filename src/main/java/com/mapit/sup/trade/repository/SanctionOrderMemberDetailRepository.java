/*
 * package com.mapit.sup.trade.repository;
 * 
 * import com.mapit.sup.trade.dto.SanctionOrderDetailsDto; import
 * com.mapit.sup.trade.entity.SanctionOrderMemberDetail; import
 * org.springframework.data.jpa.repository.JpaRepository; import
 * org.springframework.data.jpa.repository.Query; import
 * org.springframework.stereotype.Repository;
 * 
 * import java.util.List;
 * 
 * @Repository public interface SanctionOrderMemberDetailRepository extends
 * JpaRepository<SanctionOrderMemberDetail,Long> {
 * 
 * 
 * List<SanctionOrderMemberDetail>findBySanctionOrderNumber(Integer soNo);
 * 
 * 
 * @Query(""" SELECT new com.mapit.sup.trade.dto.SanctionOrderDetailsDto(
 * s.sanctionOrderNumber, COUNT(s.id), SUM(s.individualAmount),
 * MIN(s.dateCreated) ) FROM SanctionOrderMemberDetail s GROUP BY
 * s.sanctionOrderNumber """) List<SanctionOrderDetailsDto>
 * getSanctionOrderSummary();
 * 
 * 
 * }
 */

package com.mapit.sup.trade.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.mapit.sup.trade.entity.SanctionOrderMemberDetail;

public interface SanctionOrderMemberDetailRepository extends JpaRepository<SanctionOrderMemberDetail, Long> {

    List<SanctionOrderMemberDetail> findBySanctionOrderNumberOrderByIdAsc(Long sanctionOrderNumber);

    boolean existsByPortalReferenceNo(String portalReferenceNo);
    
    @Query(value = "select * from sanction_order_member_detail where sanction_order_number = :sanctionOrderNumber order by id asc", nativeQuery = true)
    List<SanctionOrderMemberDetail> findBySanctionOrderNumber(Long sanctionOrderNumber);
    
    @Query(value = "select * from sanction_order_member_detail where sanction_order_number = :sanctionOrderNumber and portal_reference_no = :portalReferenceNo limit 1", nativeQuery = true)
    Optional<SanctionOrderMemberDetail> findBySanctionOrderNumberAndPortalReferenceNo(Long sanctionOrderNumber, String portalReferenceNo);
}

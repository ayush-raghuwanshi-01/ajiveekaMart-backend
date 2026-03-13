package com.mapit.sup.trade.repository;

import com.mapit.sup.trade.entity.SanctionOrderMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SanctionOrderMasterRepository extends JpaRepository<SanctionOrderMaster,Long> {

    Boolean existsByOrderItemId(Long orderItemId);

    @Query("SELECT s.orderItemId FROM SanctionOrderMaster s WHERE s.orderItemId IN :orderItemIds")
    List<Long> findExistingOrderItemIds(@Param("orderItemIds") List<Long> orderItemIds);

    Long countByDateCreatedBetween(LocalDateTime start, LocalDateTime end);

}

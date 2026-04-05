package com.mapit.sup.trade.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.mapit.sup.trade.entity.SanctionOrderMaster;

public interface SanctionOrderMasterRepository extends JpaRepository<SanctionOrderMaster, Long> {

  //  Optional<SanctionOrderMaster> findBySanctionOrderNumber(Long sanctionOrderNumber);
    
    @Query(value = "select * from sanction_order_master where sanction_order_number = :sanctionOrderNumber limit 1", nativeQuery = true)
    Optional<SanctionOrderMaster> findBySanctionOrderNumber(Long sanctionOrderNumber);
}

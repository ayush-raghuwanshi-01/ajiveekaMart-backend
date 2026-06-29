package com.mapit.sup.srlmOnWheels.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mapit.sup.srlmOnWheels.entity.ServiceCategoryMaster;

public interface ServiceCategoryMasterRepository extends JpaRepository<ServiceCategoryMaster,Long> {


    List<ServiceCategoryMaster> findByIsActiveTrue();
//@Query("""
//       SELECT DISTINCT c
//       FROM ServiceCategoryMaster c
//       LEFT JOIN FETCH c.subcategories s
//       WHERE c.isActive = true
//       AND (s IS NULL OR s.isActive = true)
//       ORDER BY c.orderBy ASC
//       """)
//List<ServiceCategoryMaster> findActiveCategoriesWithSubcategories();
}

package com.mapit.sup.trade.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mapit.sup.trade.entity.ProductMaster;
import com.mapit.sup.trade.entity.ProductSupplierMapping;

public interface SupplierProductMappingRepository extends JpaRepository<ProductSupplierMapping, Long> {

	ProductSupplierMapping findBySupplierId(String shgCode);

	List<ProductSupplierMapping> findBySupplierId(Long supplierId);

//	Optional<ProductSupplierMapping> findById(Long shgCode);

	List<ProductSupplierMapping> findByProductMasterAndStatus(ProductMaster productMaster, String Status);
	
	ProductSupplierMapping findFirstByProductMasterIdAndSupplierId(Long productMasterId, String supplierId);



}

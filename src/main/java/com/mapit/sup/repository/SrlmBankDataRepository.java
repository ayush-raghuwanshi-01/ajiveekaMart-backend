package com.mapit.sup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mapit.sup.entity.SrlmBankData;

@Repository
public interface SrlmBankDataRepository extends JpaRepository<SrlmBankData, Long>{
	
	public SrlmBankData findByBankName(String bankName);

	public SrlmBankData findByBankCode(Long bankCode);
	
	//public SrlmBankData findById(Long id);
	
	

}

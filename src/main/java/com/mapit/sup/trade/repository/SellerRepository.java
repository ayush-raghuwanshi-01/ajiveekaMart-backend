package com.mapit.sup.trade.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mapit.sup.entity.SrlmSHG;
import com.mapit.sup.entity.Users;


@Repository
public interface SellerRepository extends JpaRepository<SrlmSHG, Long> {
	//List<SrlmSHG> findByShgGroupCode(Users user);
    //List<SrlmSHG> findByShgGroupCode(String shgGroupCode);
	SrlmSHG findByShgGroupCode(String shgGroupCode);
}
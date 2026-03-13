package com.mapit.sup.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mapit.sup.entity.UsernameCount;



public interface UsernameCountRepository  extends JpaRepository<UsernameCount, Long> {
	
//	List<UsernameCount> findById(Long id);
	
//	Optional findById(Long id);
}

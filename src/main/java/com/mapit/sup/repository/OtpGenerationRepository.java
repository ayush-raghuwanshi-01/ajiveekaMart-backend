package com.mapit.sup.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mapit.sup.entity.OtpGeneration;
public interface OtpGenerationRepository extends
		JpaRepository<OtpGeneration, String> {

	OtpGeneration findByEmailIdMobileNo(String emailId);

}

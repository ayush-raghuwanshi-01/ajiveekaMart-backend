package com.mapit.sup.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mapit.sup.entity.UserDepartment;

public interface UserDepartmentRepository extends JpaRepository<UserDepartment, Long>{

	UserDepartment findByUserId(Long id);

}

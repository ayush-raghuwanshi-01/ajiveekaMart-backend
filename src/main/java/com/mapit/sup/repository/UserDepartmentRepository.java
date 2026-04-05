package com.mapit.sup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mapit.sup.entity.UserDepartment;

public interface UserDepartmentRepository extends JpaRepository<UserDepartment, Long>{

	UserDepartment findByUserId(Long id);
	
	@Query(value = "SELECT ud.office_id FROM tbl_department_user ud WHERE ud.user_id = :userId LIMIT 1", 
		       nativeQuery = true)
		Long findOfficeIdByUserId(@Param("userId") Long userId);

}

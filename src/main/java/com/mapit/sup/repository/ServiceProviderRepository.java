package com.mapit.sup.repository;

import com.mapit.sup.entity.ServiceProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceProviderRepository extends JpaRepository<ServiceProvider,Long> {

    Boolean existsByMobileNo(String mobileNo);

}

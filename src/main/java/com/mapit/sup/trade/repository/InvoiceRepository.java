package com.mapit.sup.trade.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.trade.entity.Invoice;
import com.mapit.sup.trade.order.dto.InvoiceResponseDTO;

import java.util.Optional;
import java.util.List;


@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

	// Find invoice by orderId
	Invoice findByOrderId(Long orderId);


}

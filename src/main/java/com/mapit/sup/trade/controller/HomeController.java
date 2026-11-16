package com.mapit.sup.trade.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.trade.dto.FaqRequestDTO;
import com.mapit.sup.trade.entity.Faq_master;
import com.mapit.sup.trade.service.FaqService;
import com.mapit.sup.trade.service.HomeService;

@RequestMapping("/home")
@RestController
public class HomeController {
	@Autowired
	HomeService homeService;
	@Autowired
	private FaqService faqService;

	@ResponseBody
	@GetMapping("/homeDetails")
	public Map<String, Long> getHomeDetails() {
		return homeService.getHomeDetails();
	}

	// CREATE
	@PostMapping("/faqs")
	public ResponseEntity<Faq_master> createFaq(@RequestBody FaqRequestDTO dto) {
		return ResponseEntity.ok(faqService.createFaq(dto));
	}

	@GetMapping("/faqsall")
	public ResponseEntity<List<FaqRequestDTO>> getFaqsadmin() {
		return ResponseEntity.ok(faqService.getFaqsadmin());
	}
	
	@GetMapping("/faqs")
	public ResponseEntity<List<FaqRequestDTO>> getFaqs() {
		return ResponseEntity.ok(faqService.getFaqs());
	}

	@PutMapping("/faqs/{id}")
	public ResponseEntity<Faq_master> updateFaq(@PathVariable Long id, @RequestBody FaqRequestDTO dto) {
		return ResponseEntity.ok(faqService.updateFaq(id, dto));
	}

	@DeleteMapping("/faqs/{id}")
	public ResponseEntity<String> deleteFaq(@PathVariable Long id) {
		faqService.deleteFaq(id);
		return ResponseEntity.ok("FAQ deleted successfully");
	}
}

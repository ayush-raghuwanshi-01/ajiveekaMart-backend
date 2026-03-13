package com.mapit.sup.trade.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.entity.Users;
import com.mapit.sup.service.UserService;
import com.mapit.sup.trade.dto.CustomerAddressDto;
import com.mapit.sup.trade.entity.Customer;
import com.mapit.sup.trade.entity.CustomerAddress;
import com.mapit.sup.trade.repository.CustomerAddressRepository;
import com.mapit.sup.trade.repository.CustomerRepository;
import com.mapit.sup.trade.service.CustomerAddressService;
import com.mapit.sup.trade.service.CustomerService;

import jakarta.websocket.server.PathParam;

@RequestMapping("/api/customerAddress")
@RestController
public class CustomerAddressController {
		
	@Autowired
	CustomerRepository customerRepository;
	
	@Autowired
	CustomerAddressService customerAddressService;
	
	@GetMapping("/getCustomerAddresses")
	public List<CustomerAddress> getAddresses(@RequestParam Long userId){
		
		Customer customer = customerRepository.findByUsers_Id(userId);
		return customerAddressService.getAddresses(customer.getId());
	}
	
	@PostMapping("/addCustomerAddress")
	public CustomerAddressDto saveNewAddress(@RequestBody CustomerAddressDto cutoAddress) {
		return customerAddressService.saveNewAddress(cutoAddress);
	}
	
	@PutMapping("/deleteCustomerAddress/{id}")
	public String deleteCustomerAddress(@PathVariable Long id) {
			return customerAddressService.deleteCustomerAddress(id);
	}
	
}

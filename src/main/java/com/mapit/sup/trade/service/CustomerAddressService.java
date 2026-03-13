package com.mapit.sup.trade.service;

import java.util.List;

import com.mapit.sup.trade.dto.CustomerAddressDto;
import com.mapit.sup.trade.entity.CustomerAddress;

public interface CustomerAddressService {
	
	public List<CustomerAddress> getAddresses(Long customerId);

	public CustomerAddressDto saveNewAddress(CustomerAddressDto cutoAddress);

	public String deleteCustomerAddress(Long id);
}

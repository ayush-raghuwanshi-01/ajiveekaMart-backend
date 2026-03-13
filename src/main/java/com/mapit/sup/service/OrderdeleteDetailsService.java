package com.mapit.sup.service;

import jakarta.servlet.http.HttpServletRequest;

import com.mapit.sup.bean.OrderIdDetailBean;
import com.mapit.sup.entity.OrderDeleteDetails;

public interface OrderdeleteDetailsService {
	
	public OrderDeleteDetails save(OrderDeleteDetails orderDeleteDetails,HttpServletRequest request);
	
	/*
	 * public String deleteAndUpdateDataByOrderId(OrderIdDetailBean
	 * orderIdDetailBean);
	 */
	
	

}

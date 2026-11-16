package com.mapit.sup.mapitEkyc.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.mapit.sup.bean.CancelledOrderResponseBean;
import com.mapit.sup.bean.ProfileBean;
import com.mapit.sup.controller.DepartmentController;
import com.mapit.sup.dao.UniformOrderCancelledDataStatusDAO;
import com.mapit.sup.entity.UniformOrderCancelledDataStatus;
import com.mapit.sup.repository.UniformOrderCancelledDataStatusRepository;
import com.mapit.sup.service.UniformOrderCancelledDataStatusService;

@Service
public class UniformOrderCancelledDataStatusServiceImpl implements UniformOrderCancelledDataStatusService {
	public static final Logger logger = LoggerFactory.getLogger(DepartmentController.class);
	@Autowired
	UniformOrderCancelledDataStatusRepository uniformOrderCancelledDataStatusRepository;
	
	@Autowired

	UniformOrderCancelledDataStatusDAO uniformOrderCancelledDataStatusDAO;

	@Override
	public List<CancelledOrderResponseBean> getCancellOrderInformation(Pageable pageable, ProfileBean userProfileBean,
			Map<String, String> requestMap) {
		List<CancelledOrderResponseBean> beanList = new ArrayList<>();
		Map<String, CancelledOrderResponseBean> groupedData = new HashMap<>();
		try {
			beanList = uniformOrderCancelledDataStatusDAO.getCancellOrderInformation(pageable, userProfileBean,
					requestMap);

		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Exception Occured while fetching CancelledOrderResponseBean List " + e);
		}

		// TODO Auto-generated method stub
		return beanList;
	}

	@Override
	public int getTotalRecords(Pageable pageable, ProfileBean userProfileBean, Map<String, String> requestMap) {
		// TODO Auto-generated method stub
		return uniformOrderCancelledDataStatusDAO.getCancellOrderInformationCount(pageable, userProfileBean,
				requestMap);
	}

	@Override
	public UniformOrderCancelledDataStatus findByOrderId(String orderId) {
		// TODO Auto-generated method stub
		return uniformOrderCancelledDataStatusRepository.findByOrderId(orderId);
	}

}

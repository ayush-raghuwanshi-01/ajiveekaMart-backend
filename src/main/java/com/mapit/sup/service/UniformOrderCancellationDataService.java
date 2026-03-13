package com.mapit.sup.service;

import java.net.UnknownHostException;
import java.util.List;
import java.util.Map;

import com.mapit.sup.bean.CancellationOrderDataBean;
import com.mapit.sup.entity.UniformOrderCancellationData;
import com.mapit.sup.response.Response;

public interface UniformOrderCancellationDataService {
	
	public Map<Long, String> save (List<UniformOrderCancellationData> uniformOrderCancellationData)throws UnknownHostException;

	/* public String BulkOrderCancellation(Map<Long, String> schCodeAndOrderId); */

	/* public Map<Long, String> saveOrders(List<String> orderIds); */

	 
	

	//public String deleteAndUpdateDataByOrderId(CancellationOrderDataBean cancellationOrderDataBean);

}

package com.mapit.sup.service;

import com.mapit.sup.bean.ResponseObject;
import com.mapit.sup.bean.ServiceProviderRequestBean;
import com.mapit.sup.dto.VerifyShgResponseDto;

public interface SrlmOnWheelsService {

    VerifyShgResponseDto verifyShg(String memberCode);

    ResponseObject registerServiceProvider(ServiceProviderRequestBean serviceProviderRequestBean);
}

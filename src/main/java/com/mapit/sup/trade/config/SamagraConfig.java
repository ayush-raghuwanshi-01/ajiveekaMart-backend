package com.mapit.sup.trade.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SamagraConfig {

    @Value("${samagra.api.url}")
    private String apiUrl;

    @Value("${samagra.token.key}")
    private String tokenKey;

    @Value("${samagra.encrypt.key}")
    private String encryptKey;

    @Value("${samagra.dept.code}")
    private String deptCode;

    @Value("${samagra.app.code}")
    private String appCode;

    @Value("${samagra.service.code}")
    private String serviceCode;

	public String getApiUrl() {
		return apiUrl;
	}

	public void setApiUrl(String apiUrl) {
		this.apiUrl = apiUrl;
	}

	public String getTokenKey() {
		return tokenKey;
	}

	public void setTokenKey(String tokenKey) {
		this.tokenKey = tokenKey;
	}

	public String getEncryptKey() {
		return encryptKey;
	}

	public void setEncryptKey(String encryptKey) {
		this.encryptKey = encryptKey;
	}

	public String getDeptCode() {
		return deptCode;
	}

	public void setDeptCode(String deptCode) {
		this.deptCode = deptCode;
	}

	public String getAppCode() {
		return appCode;
	}

	public void setAppCode(String appCode) {
		this.appCode = appCode;
	}

	public String getServiceCode() {
		return serviceCode;
	}

	public void setServiceCode(String serviceCode) {
		this.serviceCode = serviceCode;
	}

    
    
}

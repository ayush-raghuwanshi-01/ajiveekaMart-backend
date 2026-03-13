package com.mapit.sup.trade.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "unipay")
public class UniPayProperties {
    private String serviceKey;
    private String encryptionKey;
    private String iv;
    private String societyCode;
    private String actionUrl;
    private String returnUrl;

    private String country;
    private String defaultState;
    private String defaultCity;
    private String defaultAddress;
    private String defaultPincode;
    private String officeName;

    private Integer paymentForCode;
    private Integer otherParameters;
    private Integer paymentType;
    private Integer actionId;
    private String statusQueryUrl;
    
	public String getServiceKey() {
		return serviceKey;
	}
	public void setServiceKey(String serviceKey) {
		this.serviceKey = serviceKey;
	}
	public String getEncryptionKey() {
		return encryptionKey;
	}
	public void setEncryptionKey(String encryptionKey) {
		this.encryptionKey = encryptionKey;
	}
	public String getIv() {
		return iv;
	}
	public void setIv(String iv) {
		this.iv = iv;
	}
	public String getSocietyCode() {
		return societyCode;
	}
	public void setSocietyCode(String societyCode) {
		this.societyCode = societyCode;
	}
	public String getActionUrl() {
		return actionUrl;
	}
	public void setActionUrl(String actionUrl) {
		this.actionUrl = actionUrl;
	}
	public String getReturnUrl() {
		return returnUrl;
	}
	public void setReturnUrl(String returnUrl) {
		this.returnUrl = returnUrl;
	}
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getDefaultState() {
		return defaultState;
	}
	public void setDefaultState(String defaultState) {
		this.defaultState = defaultState;
	}
	public String getDefaultCity() {
		return defaultCity;
	}
	public void setDefaultCity(String defaultCity) {
		this.defaultCity = defaultCity;
	}
	public String getDefaultAddress() {
		return defaultAddress;
	}
	public void setDefaultAddress(String defaultAddress) {
		this.defaultAddress = defaultAddress;
	}
	public String getDefaultPincode() {
		return defaultPincode;
	}
	public void setDefaultPincode(String defaultPincode) {
		this.defaultPincode = defaultPincode;
	}
	public String getOfficeName() {
		return officeName;
	}
	public void setOfficeName(String officeName) {
		this.officeName = officeName;
	}
	public Integer getPaymentForCode() {
		return paymentForCode;
	}
	public void setPaymentForCode(Integer paymentForCode) {
		this.paymentForCode = paymentForCode;
	}
	public Integer getOtherParameters() {
		return otherParameters;
	}
	public void setOtherParameters(Integer otherParameters) {
		this.otherParameters = otherParameters;
	}
	public Integer getPaymentType() {
		return paymentType;
	}
	public void setPaymentType(Integer paymentType) {
		this.paymentType = paymentType;
	}
	public Integer getActionId() {
		return actionId;
	}
	public void setActionId(Integer actionId) {
		this.actionId = actionId;
	}
	public String getStatusQueryUrl() {
		return statusQueryUrl;
	}
	public void setStatusQueryUrl(String statusQueryUrl) {
		this.statusQueryUrl = statusQueryUrl;
	}
}

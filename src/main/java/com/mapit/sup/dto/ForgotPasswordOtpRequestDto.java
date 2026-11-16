package com.mapit.sup.dto;

public class ForgotPasswordOtpRequestDto {



    private String mobile;
    private String userId;

    public ForgotPasswordOtpRequestDto() {
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
package com.mapit.sup.dto;

public class VerifyShgResponseDto {

    private Boolean isShgMember;

    private String message ;

    private ShgDetailsResponseDto shgData;

    //getter and setters


    public Boolean getIsShgMember() {
        return isShgMember;
    }

    public void setIsShgMember(Boolean shgMember) {
        isShgMember = shgMember;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ShgDetailsResponseDto getShgData() {
        return shgData;
    }

    public void setShgData(ShgDetailsResponseDto shgData) {
        this.shgData = shgData;
    }
}

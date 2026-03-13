package com.mapit.sup.trade.dto;

import java.util.List;

public class CreateSanctionOrderResponse {

    private int membersCount;
    private boolean success;
    private String message;
    private Integer sanctionOrderNumber;




   // private List<String> createdSanctionedNumbersList;

    public int getMembersCount() {
        return membersCount;
    }

    public void setMembersCount(int membersCount) {
        this.membersCount = membersCount;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getSanctionOrderNumber() {
        return sanctionOrderNumber;
    }

    public void setSanctionOrderNumber(Integer sanctionOrderNumber) {
        this.sanctionOrderNumber = sanctionOrderNumber;
    }
}

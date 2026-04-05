package com.mapit.sup.trade.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UnipaySanctionStatusDto {

    @JsonProperty("Sanction_Order_ID")
    private String sanctionOrderId;

    @JsonProperty("Sanction_Date")
    private String sanctionDate;

    @JsonProperty("Status")
    private String status;

    public String getSanctionOrderId() {
        return sanctionOrderId;
    }

    public void setSanctionOrderId(String sanctionOrderId) {
        this.sanctionOrderId = sanctionOrderId;
    }

    public String getSanctionDate() {
        return sanctionDate;
    }

    public void setSanctionDate(String sanctionDate) {
        this.sanctionDate = sanctionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

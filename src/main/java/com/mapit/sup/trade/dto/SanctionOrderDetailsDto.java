package com.mapit.sup.trade.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SanctionOrderDetailsDto {


    private Integer sanctionOrderNumber;

   
    private Long totalMembers;


    private BigDecimal totalAmount;

    private LocalDateTime dateCreated;


    // getter and setters


    public SanctionOrderDetailsDto(Integer sanctionOrderNumber, Long totalMembers, BigDecimal totalAmount, LocalDateTime dateCreated) {
        this.sanctionOrderNumber = sanctionOrderNumber;
        this.totalMembers = totalMembers;
        this.totalAmount = totalAmount;
        this.dateCreated = dateCreated;
    }

    public Integer getSanctionOrderNumber() {
        return sanctionOrderNumber;
    }

    public void setSanctionOrderNumber(Integer sanctionOrderNumber) {
        this.sanctionOrderNumber = sanctionOrderNumber;
    }

    public Long getTotalMembers() {
        return totalMembers;
    }

    public void setTotalMembers(Long totalMembers) {
        this.totalMembers = totalMembers;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }
}

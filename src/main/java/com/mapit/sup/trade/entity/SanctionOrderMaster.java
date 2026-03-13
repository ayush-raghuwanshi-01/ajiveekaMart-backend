package com.mapit.sup.trade.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class SanctionOrderMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sanctionOrderNumber;

    @Column(name = "order_item_id")
    private Long orderItemId;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "order_no")
    private String orderNo;

    @Column(name = "sanction_order_status_id")
    private Long sanctionOrderStatusId;

    @Column(name = "shg_code")
    private String shgCode;

    @Column(name = "shg_name")
    private String shgName;

    @Column(name = "shg_mobile")
    private String shgMobile;

    @Column(name = "members_count")
    private Long membersCount;

    @Column(name = "psm_id")
    private Long psmId;

    @Column(name = "product_name")
    private String productName;

//    @Column(name = "hindi_name")
//    private String hindiName;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    @Column(name = "state_id")
    private Long stateId;

    @Column(name = "district_id")
    private Long districtId;

    @Column(name = "block_id")
    private Long blockId;

    @Column(name = "date_created", insertable = false, updatable = false)
    private LocalDateTime dateCreated;

    @Column(name = "date_updated", insertable = false)
    private LocalDateTime dateUpdated;

    //getter and setters


    public String getSanctionOrderNumber() {
        return sanctionOrderNumber;
    }

    public void setSanctionOrderNumber(String sanctionOrderNumber) {
        this.sanctionOrderNumber = sanctionOrderNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Long getSanctionOrderStatusId() {
        return sanctionOrderStatusId;
    }

    public void setSanctionOrderStatusId(Long sanctionOrderStatusId) {
        this.sanctionOrderStatusId = sanctionOrderStatusId;
    }

    public String getShgCode() {
        return shgCode;
    }

    public void setShgCode(String shgCode) {
        this.shgCode = shgCode;
    }

    public String getShgName() {
        return shgName;
    }

    public void setShgName(String shgName) {
        this.shgName = shgName;
    }

    public String getShgMobile() {
        return shgMobile;
    }

    public void setShgMobile(String shgMobile) {
        this.shgMobile = shgMobile;
    }

    public Long getMembersCount() {
        return membersCount;
    }

    public void setMembersCount(Long membersCount) {
        this.membersCount = membersCount;
    }

    public Long getPsmId() {
        return psmId;
    }

    public void setPsmId(Long psmId) {
        this.psmId = psmId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

//    public String getHindiName() {
//        return hindiName;
//    }
//
//    public void setHindiName(String hindiName) {
//        this.hindiName = hindiName;
//    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Long getStateId() {
        return stateId;
    }

    public void setStateId(Long stateId) {
        this.stateId = stateId;
    }

    public Long getDistrictId() {
        return districtId;
    }

    public void setDistrictId(Long districtId) {
        this.districtId = districtId;
    }

    public Long getBlockId() {
        return blockId;
    }

    public void setBlockId(Long blockId) {
        this.blockId = blockId;
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

    public LocalDateTime getDateUpdated() {
        return dateUpdated;
    }

    public void setDateUpdated(LocalDateTime dateUpdated) {
        this.dateUpdated = dateUpdated;
    }
}

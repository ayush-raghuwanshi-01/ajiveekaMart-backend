package com.mapit.sup.trade.dto;


import com.fasterxml.jackson.annotation.JsonFormat;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public class ShgPaymentDetailsReportDto {

    //from order
    private Long orderId;
    private String orderNumber;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDateTime orderDate;
    private Long orderStatusId;
    private String paymentStatus;
    private BigDecimal totalAmount;
    private Boolean isCancelled;

    //from order_item
    private Long orderItemId;
    private String productSku;
    private String productName;
    private Long quantity;
    private BigDecimal unitPrice; //
    private BigDecimal itemTotal;

    //from product_master
    private String productCode;
    private String masterProductName;
    private String hindiName;


    //from product_suppleir_mapping
    private Long psmId;
    private BigDecimal priceMsp;
    private BigDecimal priceMrp;
    private String supplierEntityType;

    //from tbl_shg_registration_details
    private String shgGroupCode;
    private String shgGroupName;
    private String shgMobile;
    private Long stateId;
    private Long districtId;
    private Long blockId;
    private Long warehouseId;

    //is orderItemId exist in SanctionOrderMaster table;

    private Boolean isSanctioned;

    private List<ShgMemberBankDetailsDto> memberBankDetailsDtoList;

    public ShgPaymentDetailsReportDto() {
    }

    public ShgPaymentDetailsReportDto(Long orderId, String orderNumber, LocalDateTime orderDate, Long orderStatusId, String paymentStatus, BigDecimal totalAmount, Boolean isCancelled, Long orderItemId, String productSku, String productName, Long quantity, BigDecimal unitPrice, BigDecimal itemTotal, String productCode, String masterProductName, String hindiName, Long psmId, BigDecimal priceMsp, BigDecimal priceMrp, String supplierEntityType, String shgGroupCode, String shgGroupName, String shgMobile, Long stateId, Long districtId, Long blockId, Long warehouseId, Boolean isSanctioned, List<ShgMemberBankDetailsDto> memberBankDetailsDtoList) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.orderDate = orderDate;
        this.orderStatusId = orderStatusId;
        this.paymentStatus = paymentStatus;
        this.totalAmount = totalAmount;
        this.isCancelled = isCancelled;
        this.orderItemId = orderItemId;
        this.productSku = productSku;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.itemTotal = itemTotal;
        this.productCode = productCode;
        this.masterProductName = masterProductName;
        this.hindiName = hindiName;
        this.psmId = psmId;
        this.priceMsp = priceMsp;
        this.priceMrp = priceMrp;
        this.supplierEntityType = supplierEntityType;
        this.shgGroupCode = shgGroupCode;
        this.shgGroupName = shgGroupName;
        this.shgMobile = shgMobile;
        this.stateId = stateId;
        this.districtId = districtId;
        this.blockId = blockId;
        this.warehouseId = warehouseId;
        this.isSanctioned = isSanctioned;
        this.memberBankDetailsDtoList = memberBankDetailsDtoList;
    }

    //getter and setters


    public Long getPsmId() {
        return psmId;
    }

    public void setPsmId(Long psmId) {
        this.psmId = psmId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public Long getOrderStatusId() {
        return orderStatusId;
    }

    public void setOrderStatusId(Long orderStatusId) {
        this.orderStatusId = orderStatusId;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Boolean getCancelled() {
        return isCancelled;
    }

    public void setCancelled(Boolean cancelled) {
        isCancelled = cancelled;
    }

    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public String getProductSku() {
        return productSku;
    }

    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Long getQuantity() {
        return quantity;
    }

    public void setQuantity(Long quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getItemTotal() {
        return itemTotal;
    }

    public void setItemTotal(BigDecimal itemTotal) {
        this.itemTotal = itemTotal;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getMasterProductName() {
        return masterProductName;
    }

    public void setMasterProductName(String masterProductName) {
        this.masterProductName = masterProductName;
    }

    public String getHindiName() {
        return hindiName;
    }

    public void setHindiName(String hindiName) {
        this.hindiName = hindiName;
    }

    public BigDecimal getPriceMsp() {
        return priceMsp;
    }

    public void setPriceMsp(BigDecimal priceMsp) {
        this.priceMsp = priceMsp;
    }

    public BigDecimal getPriceMrp() {
        return priceMrp;
    }

    public void setPriceMrp(BigDecimal priceMrp) {
        this.priceMrp = priceMrp;
    }

    public String getSupplierEntityType() {
        return supplierEntityType;
    }

    public void setSupplierEntityType(String supplierEntityType) {
        this.supplierEntityType = supplierEntityType;
    }

    public String getShgGroupCode() {
        return shgGroupCode;
    }

    public void setShgGroupCode(String shgGroupCode) {
        this.shgGroupCode = shgGroupCode;
    }

    public String getShgGroupName() {
        return shgGroupName;
    }

    public void setShgGroupName(String shgGroupName) {
        this.shgGroupName = shgGroupName;
    }

    public String getShgMobile() {
        return shgMobile;
    }

    public void setShgMobile(String shgMobile) {
        this.shgMobile = shgMobile;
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


    public Boolean getSanctioned() {
        return isSanctioned;
    }

    public void setSanctioned(Boolean sanctioned) {
        isSanctioned = sanctioned;
    }

    public List<ShgMemberBankDetailsDto> getMemberBankDetailsDtoList() {
        return memberBankDetailsDtoList;
    }

    public void setMemberBankDetailsDtoList(List<ShgMemberBankDetailsDto> memberBankDetailsDtoList) {
        this.memberBankDetailsDtoList = memberBankDetailsDtoList;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }
}

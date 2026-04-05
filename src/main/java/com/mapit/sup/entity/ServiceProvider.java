package com.mapit.sup.entity;

import com.mapit.sup.trade.entity.FinancialYear;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "tbl_service_providers")
public class ServiceProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    //DEMOGRAPHY
    private Long districtDemographyId;
    private Long stateDemographyId;

    //BASIC INFO
    private String firstName;
    private String lastName;
    private String mobileNo;
    private String emailId;
    private String gender;
    private String dob;


    private String gstinNo;

    private String status;

    private Boolean isMobileVerified;
    private Boolean isEmailVerified;

    private String beneficiary;


  //  private String shgGroupCode;





    //  SERVICE PROVIDER FIELDS

    private String serviceName;
    private Long serviceId;
    private Double serviceCost;
    private Double gstPercent;
    private String serviceDescription;


    //SHG DETAILS
    private String shgMemberCode;
    private Boolean isShg;

    private String idProofPath;

    private Boolean isAvailable;

    private Double rating;
    private Integer totalJobsCompleted;


    //  PRESENT ADDRESS

    private String pincode;
    private String postOfficeName;
    private Long presentStateId;
    private String presentStateName;
    private Long presentDistrictId;
    private String presentDistrictName;
    //  private String presentCity;
    private String fullAddress;

    //  PERMANENT ADDRESS

//    private Long permanentStateId;
//    private String permanentStateName;
//    private Long permanentDistrictId;
//    private String permanentDistrictName;
//    private String permanentCity;
//    private String permanentPinCode;
//    private String permanentPostofficeName;
//    private String permanentFullAddress;



    //  AUDIT FIELDS

    private String createdBy;

    @CreationTimestamp
    private LocalDateTime createdDate;

    private String modifiedBy;

    @UpdateTimestamp
    private LocalDateTime modifiedDate;

    //APPROVAL FIELD
    private Boolean isApproved;
    private String approveBy;
    private LocalDateTime approveDate;

    //Financial year
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "financial_year_id")
    private FinancialYear financialYear;



    public ServiceProvider() {}

    //  GETTERS & SETTERS


    public FinancialYear getFinancialYear() {
        return financialYear;
    }

    public void setFinancialYear(FinancialYear financialYear) {
        this.financialYear = financialYear;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDistrictDemographyId() {
        return districtDemographyId;
    }

    public void setDistrictDemographyId(Long districtDemographyId) {
        this.districtDemographyId = districtDemographyId;
    }

    public Long getStateDemographyId() {
        return stateDemographyId;
    }

    public void setStateDemographyId(Long stateDemographyId) {
        this.stateDemographyId = stateDemographyId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getGstinNo() {
        return gstinNo;
    }

    public void setGstinNo(String gstinNo) {
        this.gstinNo = gstinNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getMobileVerified() {
        return isMobileVerified;
    }

    public void setMobileVerified(Boolean mobileVerified) {
        isMobileVerified = mobileVerified;
    }

    public Boolean getEmailVerified() {
        return isEmailVerified;
    }

    public void setEmailVerified(Boolean emailVerified) {
        isEmailVerified = emailVerified;
    }

    public String getBeneficiary() {
        return beneficiary;
    }

    public void setBeneficiary(String beneficiary) {
        this.beneficiary = beneficiary;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public Long getServiceId() {
        return serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public Double getServiceCost() {
        return serviceCost;
    }

    public void setServiceCost(Double serviceCost) {
        this.serviceCost = serviceCost;
    }

    public Double getGstPercent() {
        return gstPercent;
    }

    public void setGstPercent(Double gstPercent) {
        this.gstPercent = gstPercent;
    }

    public String getServiceDescription() {
        return serviceDescription;
    }

    public void setServiceDescription(String serviceDescription) {
        this.serviceDescription = serviceDescription;
    }

    public String getShgMemberCode() {
        return shgMemberCode;
    }

    public void setShgMemberCode(String shgMemberCode) {
        this.shgMemberCode = shgMemberCode;
    }

    public Boolean getShg() {
        return isShg;
    }

    public void setShg(Boolean shg) {
        isShg = shg;
    }

    public String getIdProofPath() {
        return idProofPath;
    }

    public void setIdProofPath(String idProofPath) {
        this.idProofPath = idProofPath;
    }

    public Boolean getAvailable() {
        return isAvailable;
    }

    public void setAvailable(Boolean available) {
        isAvailable = available;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Integer getTotalJobsCompleted() {
        return totalJobsCompleted;
    }

    public void setTotalJobsCompleted(Integer totalJobsCompleted) {
        this.totalJobsCompleted = totalJobsCompleted;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getPostOfficeName() {
        return postOfficeName;
    }

    public void setPostOfficeName(String postOfficeName) {
        this.postOfficeName = postOfficeName;
    }

    public Long getPresentStateId() {
        return presentStateId;
    }

    public void setPresentStateId(Long presentStateId) {
        this.presentStateId = presentStateId;
    }

    public String getPresentStateName() {
        return presentStateName;
    }

    public void setPresentStateName(String presentStateName) {
        this.presentStateName = presentStateName;
    }

    public Long getPresentDistrictId() {
        return presentDistrictId;
    }

    public void setPresentDistrictId(Long presentDistrictId) {
        this.presentDistrictId = presentDistrictId;
    }

    public String getPresentDistrictName() {
        return presentDistrictName;
    }

    public void setPresentDistrictName(String presentDistrictName) {
        this.presentDistrictName = presentDistrictName;
    }

    public String getFullAddress() {
        return fullAddress;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public String getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public LocalDateTime getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(LocalDateTime modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Boolean getApproved() {
        return isApproved;
    }

    public void setApproved(Boolean approved) {
        isApproved = approved;
    }

    public String getApproveBy() {
        return approveBy;
    }

    public void setApproveBy(String approveBy) {
        this.approveBy = approveBy;
    }

    public LocalDateTime getApproveDate() {
        return approveDate;
    }

    public void setApproveDate(LocalDateTime approveDate) {
        this.approveDate = approveDate;
    }
}
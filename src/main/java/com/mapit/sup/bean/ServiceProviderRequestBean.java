package com.mapit.sup.bean;

import org.springframework.web.multipart.MultipartFile;

public class ServiceProviderRequestBean {

    //  USER CREDENTIALS
    private String username;
    private String password;

    //  BASIC INFO
    private String firstName;
    private String lastName;
    private String mobileNo;
    private String emailId;
    private String gender;
    private String dob; // date of birth


    //  DEMOGRAPHY
    private Long districtDemographyId;
    private Long stateDemographyId;

    //  SERVICE DETAILS
    private String serviceName;
    private String description;
    private Double cost;
    private Double gst;

    //  FILE UPLOAD (ID Proof / Document)
    private MultipartFile file;

    //  SHG (optional but useful)
    private Boolean isShg;
  //  private String shgGroupCode;

    private String beneficiary;
    private String shgMemberCode;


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


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getCost() {
        return cost;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }

    public Double getGst() {
        return gst;
    }

    public void setGst(Double gst) {
        this.gst = gst;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }

    public Boolean getShg() {
        return isShg;
    }

    public void setShg(Boolean shg) {
        isShg = shg;
    }

//    public String getShgGroupCode() {
//        return shgGroupCode;
//    }
//
//    public void setShgGroupCode(String shgGroupCode) {
//        this.shgGroupCode = shgGroupCode;
//    }

    public String getBeneficiary() {
        return beneficiary;
    }

    public void setBeneficiary(String beneficiary) {
        this.beneficiary = beneficiary;
    }

    public String getShgMemberCode() {
        return shgMemberCode;
    }

    public void setShgMemberCode(String shgMemberCode) {
        this.shgMemberCode = shgMemberCode;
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
}

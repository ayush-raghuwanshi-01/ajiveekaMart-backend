package com.mapit.sup.srlmOnWheels.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_service_request_assignment")
public class ServiceRequestAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id")
    private Long requestId;

    @Column(name = "provider_id")
    private Long providerId;
    
    @Column(name = "customer_id")
    private Long customerId;
    
    @Column(name = "status")
    private String status = "PENDING";

    @Column(name = "remarks")
    private String remarks;

    @UpdateTimestamp
    @Column(name = "response_date")
    private LocalDateTime responseDate;


    @Column(name = "verification_code")
    private String verificationCode;

    // Constructors
    public ServiceRequestAssignment() {}

    public ServiceRequestAssignment(Long id, Long requestId, Long providerId, String status, String remarks, LocalDateTime responseDate, String verificationCode) {
        this.id = id;
        this.requestId = requestId;
        this.providerId = providerId;
        this.status = status;
        this.remarks = remarks;
        this.responseDate = responseDate;
        this.verificationCode = verificationCode;
    }

    //getter and setters


    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public void setId(Long id) {
        this.id = id;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public Long getProviderId() {
        return providerId;
    }

    public void setProviderId(Long providerId) {
        this.providerId = providerId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getResponseDate() {
        return responseDate;
    }

    public void setResponseDate(LocalDateTime responseDate) {
        this.responseDate = responseDate;
    }

    public String getVerificationCode() {
        return verificationCode;
    }

    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }
}

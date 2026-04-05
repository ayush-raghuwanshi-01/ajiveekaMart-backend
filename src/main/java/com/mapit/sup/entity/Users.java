package com.mapit.sup.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import org.springframework.data.annotation.LastModifiedDate;

@Entity
@Table(name = "USERS")
public class Users extends Auditable implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String username;

	private String password;

	private String name;

	@Column(name = "EMAIL_ID")
	private String emailId;

	@Column(name = "MOBILE_NO")
	private String mobileNo;

	@Column(name = "DISTRICT")
	private String district;
	
	@Column(name = "unipay_user_key")
	private String unipayUserKey;

	@Column(name = "unipay_signatory_user_key")
	private String unipaySignatoryUserKey;

	@Column(name = "token_id")
	private String tokenId;

	@Column(name = "token_generated_on")
	@LastModifiedDate
	@Temporal(TemporalType.TIMESTAMP)
	private Date tokenGeneratedOn;

	@ManyToMany(cascade = CascadeType.ALL)
	@JoinTable(name = "USER_ROLE", joinColumns = @JoinColumn(name = "ID"), inverseJoinColumns = @JoinColumn(name = "ROLE_CODE"))
	private Set<Role> role;

	private String status;

	@Column(name = "EMAIL_VERIFICATION_RANDOM_STR")
	private String verificationRandomString;

	/*
	 * @JoinColumn(name = "DISTRICT_ID", referencedColumnName = "ID")
	 * 
	 * @OneToOne private District district;
	 */

	@Column(name = "password_last_changed")
	private Date passwordLastChanged;

	@Column(name = "force_password_change")
	private String forcePasswordChange;

	public Users() {
		super();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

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

	public Set<Role> getRoles() {
		return role;
	}

	public void setRoles(Set<Role> role) {
		this.role = role;
	}

	public String getEmailId() {
		return emailId;
	}

	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String statusPendingVerification) {
		this.status = statusPendingVerification;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getVerificationRandomString() {
		return verificationRandomString;
	}

	public void setVerificationRandomString(String verificationRandomString) {
		this.verificationRandomString = verificationRandomString;
	}

	public String getDistrict() {
		return district;
	}

	public void setDistrict(String district) {
		this.district = district;
	}

	public String getTokenId() {
		return tokenId;
	}

	public void setTokenId(String tokenId) {
		this.tokenId = tokenId;
	}

	public Date getTokenGeneratedOn() {
		return tokenGeneratedOn;
	}

	public void setTokenGeneratedOn(Date tokenGeneratedOn) {
		this.tokenGeneratedOn = tokenGeneratedOn;
	}

	public Date getPasswordLastChanged() {
		return passwordLastChanged;
	}

	public void setPasswordLastChanged(Date passwordLastChanged) {
		this.passwordLastChanged = passwordLastChanged;
	}

	public String getForcePasswordChange() {
		return forcePasswordChange;
	}

	public void setForcePasswordChange(String forcePasswordChange) {
		this.forcePasswordChange = forcePasswordChange;
	}

	public String getUnipayUserKey() {
		return unipayUserKey;
	}

	public void setUnipayUserKey(String unipayUserKey) {
		this.unipayUserKey = unipayUserKey;
	}

	public String getUnipaySignatoryUserKey() {
		return unipaySignatoryUserKey;
	}

	public void setUnipaySignatoryUserKey(String unipaySignatoryUserKey) {
		this.unipaySignatoryUserKey = unipaySignatoryUserKey;
	}
	
}

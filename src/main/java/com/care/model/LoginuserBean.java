package com.care.model;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


public class LoginuserBean {

	private int loginId;
	private String loginPassword;
	private String loginRole;
	private Boolean loginActive;

	private String loginFullName;
	private String loginEmail;
	private String loginPhone;

	private String loginStaffType;
	private String loginSpecialization;
	private String loginDepartment;
	private String loginQualification;
	private Integer loginExperienceYears;
	private String loginLicenseNumber;
	private String loginShiftTiming;

	private LocalDateTime loginCreatedAt;
	private LocalDateTime loginUpdatedAt;
	public int getLoginId() {
		return loginId;
	}
	public void setLoginId(int loginId) {
		this.loginId = loginId;
	}
	public String getLoginPassword() {
		return loginPassword;
	}
	public void setLoginPassword(String loginPassword) {
		this.loginPassword = loginPassword;
	}
	public String getLoginRole() {
		return loginRole;
	}
	public void setLoginRole(String loginRole) {
		this.loginRole = loginRole;
	}
	public Boolean getLoginActive() {
		return loginActive;
	}
	public void setLoginActive(Boolean loginActive) {
		this.loginActive = loginActive;
	}
	public String getLoginFullName() {
		return loginFullName;
	}
	public void setLoginFullName(String loginFullName) {
		this.loginFullName = loginFullName;
	}
	public String getLoginEmail() {
		return loginEmail;
	}
	public void setLoginEmail(String loginEmail) {
		this.loginEmail = loginEmail;
	}
	public String getLoginPhone() {
		return loginPhone;
	}
	public void setLoginPhone(String loginPhone) {
		this.loginPhone = loginPhone;
	}
	public String getLoginStaffType() {
		return loginStaffType;
	}
	public void setLoginStaffType(String loginStaffType) {
		this.loginStaffType = loginStaffType;
	}
	public String getLoginSpecialization() {
		return loginSpecialization;
	}
	public void setLoginSpecialization(String loginSpecialization) {
		this.loginSpecialization = loginSpecialization;
	}
	public String getLoginDepartment() {
		return loginDepartment;
	}
	public void setLoginDepartment(String loginDepartment) {
		this.loginDepartment = loginDepartment;
	}
	public String getLoginQualification() {
		return loginQualification;
	}
	public void setLoginQualification(String loginQualification) {
		this.loginQualification = loginQualification;
	}
	public Integer getLoginExperienceYears() {
		return loginExperienceYears;
	}
	public void setLoginExperienceYears(Integer loginExperienceYears) {
		this.loginExperienceYears = loginExperienceYears;
	}
	public String getLoginLicenseNumber() {
		return loginLicenseNumber;
	}
	public void setLoginLicenseNumber(String loginLicenseNumber) {
		this.loginLicenseNumber = loginLicenseNumber;
	}
	public String getLoginShiftTiming() {
		return loginShiftTiming;
	}
	public void setLoginShiftTiming(String loginShiftTiming) {
		this.loginShiftTiming = loginShiftTiming;
	}
	public LocalDateTime getLoginCreatedAt() {
		return loginCreatedAt;
	}
	public void setLoginCreatedAt(LocalDateTime loginCreatedAt) {
		this.loginCreatedAt = loginCreatedAt;
	}
	public LocalDateTime getLoginUpdatedAt() {
		return loginUpdatedAt;
	}
	public void setLoginUpdatedAt(LocalDateTime loginUpdatedAt) {
		this.loginUpdatedAt = loginUpdatedAt;
	}
	
	

}

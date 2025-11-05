package com.smartqueue.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
public class SmsLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String phoneNumber;
    private String message;
    private LocalDateTime timestamp;
    private String status; // SENT / FAILED
    private String sid;    // Twilio SID if available
	public Long getId() {
		return id;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public String getMessage() {
		return message;
	}
	public LocalDateTime getTimestamp() {
		return timestamp;
	}
	public String getStatus() {
		return status;
	}
	public String getSid() {
		return sid;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public void setTimestamp(LocalDateTime timestamp) {
		this.timestamp = timestamp;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public void setSid(String sid) {
		this.sid = sid;
	}

    
}

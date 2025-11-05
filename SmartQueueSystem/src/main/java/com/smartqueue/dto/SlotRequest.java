// src/main/java/com/smartqueue/dto/SlotRequest.java
package com.smartqueue.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class SlotRequest {
    private Long storeId;
    private LocalDate date;
    private LocalTime time;
    private Integer tokenNumber; // capacity / token number
    private String status; // optional initial status (BOOKED/AVAILABLE)
	public Long getStoreId() {
		return storeId;
	}
	public void setStoreId(Long storeId) {
		this.storeId = storeId;
	}
	public LocalDate getDate() {
		return date;
	}
	public void setDate(LocalDate date) {
		this.date = date;
	}
	public LocalTime getTime() {
		return time;
	}
	public void setTime(LocalTime time) {
		this.time = time;
	}
	public Integer getTokenNumber() {
		return tokenNumber;
	}
	public void setTokenNumber(Integer tokenNumber) {
		this.tokenNumber = tokenNumber;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
}


// src/main/java/com/smartqueue/dto/SlotRangeRequest.java
package com.smartqueue.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class SlotRangeRequest {
    private Long storeId;
    private LocalDate fromDate;
    private LocalDate toDate;
    private LocalTime startTime; // e.g., 09:00
    private LocalTime endTime;   // e.g., 17:00
    private int intervalMinutes; // e.g., 60
    private Integer tokenNumber; // capacity for each slot
	public Long getStoreId() {
		return storeId;
	}
	public void setStoreId(Long storeId) {
		this.storeId = storeId;
	}
	public LocalDate getFromDate() {
		return fromDate;
	}
	public void setFromDate(LocalDate fromDate) {
		this.fromDate = fromDate;
	}
	public LocalDate getToDate() {
		return toDate;
	}
	public void setToDate(LocalDate toDate) {
		this.toDate = toDate;
	}
	public LocalTime getStartTime() {
		return startTime;
	}
	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}
	public LocalTime getEndTime() {
		return endTime;
	}
	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}
	public int getIntervalMinutes() {
		return intervalMinutes;
	}
	public void setIntervalMinutes(int intervalMinutes) {
		this.intervalMinutes = intervalMinutes;
	}
	public Integer getTokenNumber() {
		return tokenNumber;
	}
	public void setTokenNumber(Integer tokenNumber) {
		this.tokenNumber = tokenNumber;
	}
   
}


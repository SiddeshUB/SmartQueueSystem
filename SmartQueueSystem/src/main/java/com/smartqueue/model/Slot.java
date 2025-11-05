package com.smartqueue.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class Slot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate date;
    private LocalTime time;
    private int tokenNumber;
    private String status; // AVAILABLE, BOOKED, COMPLETED

    @ManyToOne
    @JoinColumn(name = "store_id")
    private Store store;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

	public Long getId() {
		return id;
	}

	public LocalDate getDate() {
		return date;
	}

	public LocalTime getTime() {
		return time;
	}

	public int getTokenNumber() {
		return tokenNumber;
	}

	public String getStatus() {
		return status;
	}

	public Store getStore() {
		return store;
	}
	public User getUser() {
		return user;
	}
	public void setId(Long id) {
		this.id = id;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public void setTime(LocalTime time) {
		this.time = time;
	}

	public void setTokenNumber(int tokenNumber) {
		this.tokenNumber = tokenNumber;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setStore(Store store) {
		this.store = store;
	}
	public void setUser(User user) {
		this.user = user;
	}
}

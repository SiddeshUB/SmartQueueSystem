package com.smartqueue.model;

import jakarta.persistence.*;

@Entity
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private String phone;
 // ✅ New field to store image path or URL
    private String imageUrl;
    
    public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	@OneToOne
    @JoinColumn(name = "manager_id")
    private StoreManager manager;

    // Constructors
    public Store() {}

    public Store(String name, String address, String phone) {
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    public StoreManager getManager() {
		return manager;
	}

	public void setManager(StoreManager manager) {
		this.manager = manager;
	}

	// Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}

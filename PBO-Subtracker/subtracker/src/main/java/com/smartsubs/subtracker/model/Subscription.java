package com.smartsubs.subtracker.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String providerName;

    @Column(nullable = false)
    private Double price;

    private LocalDate renewalDate;
    
    /**
     * Menggunakan length = 1000 karena URL gambar dari internet 
     * seringkali melebihi batas standar (255 karakter).
     */
    @Column(length = 1000)
    private String imageUrl;

    /**
     * FetchType.LAZY untuk efisiensi memori.
     * Tidak mengambil data User kecuali benar-benar dibutuhkan.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Constructor Kosong (Wajib untuk JPA/Hibernate)
    public Subscription() {}

    // Constructor untuk inisialisasi Katalog di Controller
    public Subscription(String providerName, Double price, String imageUrl) {
        this.providerName = providerName;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    /**
     * Method krusial untuk Dashboard.
     * Menghitung selisih hari antara hari ini dan tanggal perpanjangan.
     */
    public long getDaysLeft() {
        if (renewalDate == null) return 0;
        long days = ChronoUnit.DAYS.between(LocalDate.now(), renewalDate);
        return Math.max(days, 0); // Memastikan tidak mengembalikan angka negatif jika lewat hari
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public LocalDate getRenewalDate() {
        return renewalDate;
    }

    public void setRenewalDate(LocalDate renewalDate) {
        this.renewalDate = renewalDate;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
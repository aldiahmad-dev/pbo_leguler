package com.smartsubs.subtracker.repository;

import com.smartsubs.subtracker.model.Subscription;
import com.smartsubs.subtracker.model.User; // Pastikan ini di-import
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List; // Pastikan ini di-import

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    
    // Tambahkan baris ini agar Spring tahu cara mencari data berdasarkan User
    List<Subscription> findByUser(User user);
    
}
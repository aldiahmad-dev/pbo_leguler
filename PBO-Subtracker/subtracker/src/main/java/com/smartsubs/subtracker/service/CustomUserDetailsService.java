package com.smartsubs.subtracker.service;

import com.smartsubs.subtracker.model.User;
import com.smartsubs.subtracker.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority; // Import baru
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    
    public CustomUserDetailsService(UserRepository userRepository) { 
        this.userRepository = userRepository; 
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if (user == null) throw new UsernameNotFoundException("User tidak ditemukan");
        
        // MENGAMBIL ROLE DARI DATABASE DAN MEMBERIKANNYA KE SPRING SECURITY
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(user.getRole());
        
        return new org.springframework.security.core.userdetails.User(
            user.getUsername(), 
            user.getPassword(), 
            Collections.singletonList(authority) // Role dimasukkan di sini!
        );
    }
}
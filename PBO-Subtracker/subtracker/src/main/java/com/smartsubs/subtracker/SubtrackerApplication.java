package com.smartsubs.subtracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class SubtrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SubtrackerApplication.class, args);
    }
} // <-- Perhatikan, class utama ditutup di sini

// Class konfigurasi diletakkan DI LUAR class utama
// Ubah namanya dari MvcConfig menjadi UploadConfig
@Configuration
class UploadConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // Biar folder "uploads" bisa diakses via URL /uploads/namafile.jpg
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}
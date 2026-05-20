package com.smartsubs.subtracker.controller;

import com.smartsubs.subtracker.model.Subscription;
import com.smartsubs.subtracker.model.User;
import com.smartsubs.subtracker.repository.SubscriptionRepository;
import com.smartsubs.subtracker.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder; // Ditambahkan untuk perbaikan login
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class MainController {

    private final UserRepository userRepo;
    private final SubscriptionRepository subRepo;
    private final PasswordEncoder passwordEncoder; // Ditambahkan untuk perbaikan login

    // Update Constructor untuk menyertakan PasswordEncoder
    public MainController(UserRepository userRepo, SubscriptionRepository subRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.subRepo = subRepo;
        this.passwordEncoder = passwordEncoder;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;
        return userRepo.findByUsername(auth.getName());
    }

    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String homePage(Model model) {
        User user = getCurrentUser();
        if (user == null) return "redirect:/login";

        model.addAttribute("username", user.getUsername());
        model.addAttribute("userRole", user.getRole());

        if ("ROLE_ADMIN".equals(user.getRole())) {
            setupAdminDashboard(model);
            return "admin-dashboard";
        }

        setupUserDashboard(user, model);
        return "home";
    }

    @GetMapping("/my-subscriptions")
    public String mySubscriptions(Model model) {
        User user = getCurrentUser();
        if (user == null) return "redirect:/login";

        List<Subscription> subs = subRepo.findByUser(user);
        model.addAttribute("subscriptions", subs);

        List<ServiceCatalog> catalog = List.of(
            new ServiceCatalog("YouTube Premium", "https://upload.wikimedia.org/wikipedia/commons/e/ef/Youtube_logo.png", List.of(
                new Plan("Weekly", 15000.0, 7),
                new Plan("Monthly", 59000.0, 30),
                new Plan("Yearly", 550000.0, 365)
            )),
            new ServiceCatalog("Spotify Premium", "https://upload.wikimedia.org/wikipedia/commons/1/19/Spotify_logo_without_text.svg", List.of(
                new Plan("Weekly", 12000.0, 7),
                new Plan("Monthly", 54990.0, 30),
                new Plan("Yearly", 499000.0, 365)
            )),
            new ServiceCatalog("Netflix Premium", "https://upload.wikimedia.org/wikipedia/commons/0/08/Netflix_2015_logo.svg", List.of(
                new Plan("Weekly", 45000.0, 7),
                new Plan("Monthly", 186000.0, 30),
                new Plan("Yearly", 1700000.0, 365)
            )),
            new ServiceCatalog("Disney+ Hotstar", "https://upload.wikimedia.org/wikipedia/commons/3/3e/Disney%2B_logo.svg", List.of(
                new Plan("Weekly", 10000.0, 7),
                new Plan("Monthly", 39000.0, 30),
                new Plan("Yearly", 350000.0, 365)
            )),
            new ServiceCatalog("Adobe Creative Cloud", "https://upload.wikimedia.org/wikipedia/commons/4/4c/Adobe_Creative_Cloud_rainbow_icon.svg", List.of(
                new Plan("Weekly", 50000.0, 7),
                new Plan("Monthly", 190000.0, 30),
                new Plan("Yearly", 2000000.0, 365)
            ))
        );
        model.addAttribute("products", catalog);

        return "my-subscriptions";
    }

    @GetMapping("/subscription/payment-process")
    public String showPayment(@RequestParam String name, 
                              @RequestParam double price, 
                              @RequestParam String imageUrl, 
                              @RequestParam(defaultValue = "30") int duration,
                              @RequestParam(defaultValue = "Monthly") String level,
                              Model model) {
        model.addAttribute("name", name);
        model.addAttribute("price", price);
        model.addAttribute("imageUrl", imageUrl);
        model.addAttribute("duration", duration);
        model.addAttribute("level", level);
        return "payment-page";
    }

    @PostMapping("/subscription/purchase")
    public String purchaseSubscription(@RequestParam String name, 
                                        @RequestParam double price, 
                                        @RequestParam String imageUrl,
                                        @RequestParam(defaultValue = "30") int duration,
                                        @RequestParam(defaultValue = "Monthly") String level) {
        User user = getCurrentUser();
        if (user == null) return "redirect:/login";

        Subscription newSub = new Subscription();
        newSub.setProviderName(name + " (" + level + ")"); 
        newSub.setPrice(price);
        newSub.setImageUrl(imageUrl);
        newSub.setRenewalDate(LocalDate.now().plusDays(duration));
        newSub.setUser(user);

        subRepo.save(newSub);
        return "redirect:/home";
    }

    @GetMapping("/subscription/cancel/{id}")
    public String cancelSubscription(@PathVariable Long id) {
        subRepo.deleteById(id);
        return "redirect:/home";
    }

    // --- FITUR ADMIN BARU ---

    private void setupAdminDashboard(Model model) {
        List<User> allUsers = userRepo.findAll();
        List<Subscription> allSubs = subRepo.findAll();

        // 1. Quick Stats
        model.addAttribute("totalUsers", userRepo.count());
        model.addAttribute("totalData", subRepo.count());
        
        double totalRevenue = allSubs.stream()
                .mapToDouble(s -> s.getPrice() != null ? s.getPrice() : 0.0)
                .sum();
        model.addAttribute("totalRevenue", totalRevenue);

        // 2. Daftar Admin (Tabel Kiri)
        List<User> admins = allUsers.stream()
                .filter(u -> "ROLE_ADMIN".equals(u.getRole()))
                .collect(Collectors.toList());
        model.addAttribute("admins", admins);

        // 3. Manajemen User (Tabel Kanan)
        List<User> members = allUsers.stream()
                .filter(u -> !"ROLE_ADMIN".equals(u.getRole()))
                .collect(Collectors.toList());
        model.addAttribute("users", members);

        // --- TAMBAHAN VERSI FINAL (Dashboard Update) ---
        
        // 4. Riwayat Transaksi Terbaru (Ambil 5 data terbaru)
        List<Subscription> recentTransactions = allSubs.stream()
                .sorted(Comparator.comparing(Subscription::getId).reversed())
                .limit(5)
                .collect(Collectors.toList());
        model.addAttribute("recentTransactions", recentTransactions);

        // 5. Data Grafik Pertumbuhan (Labels & Data)
        model.addAttribute("adminChartLabels", List.of("Jan", "Feb", "Mar", "Apr", "Mei"));
        model.addAttribute("adminChartData", List.of(1, 3, 2, 4, allUsers.size()));
    }

    @PostMapping("/admin/add")
    public String addAdmin(@RequestParam String username, @RequestParam String password) {
        User newAdmin = new User();
        newAdmin.setUsername(username);
        
        // PERBAIKAN: Enkripsi password agar bisa dikenali saat login
        newAdmin.setPassword(passwordEncoder.encode(password)); 
        
        newAdmin.setRole("ROLE_ADMIN");
        newAdmin.setEnabled(true);
        userRepo.save(newAdmin);
        return "redirect:/home";
    }

    @GetMapping("/admin/user/ban/{id}")
    public String toggleUserBan(@PathVariable Long id) {
        userRepo.findById(id).ifPresent(user -> {
            user.setEnabled(!user.isEnabled());
            userRepo.save(user);
        });
        return "redirect:/home";
    }

    // --- LOGIKA USER DASHBOARD ---

    private void setupUserDashboard(User user, Model model) {
        List<Subscription> subs = subRepo.findByUser(user);
        
        double totalSpending = subs.stream()
                .mapToDouble(s -> s.getPrice() != null ? s.getPrice() : 0.0)
                .sum();
        
        double budgetLimit = 1000000.0;
        double usagePercentage = (totalSpending / budgetLimit) * 100;
        double displayPercentage = Math.min(usagePercentage, 100.0);

        List<Subscription> sortedSubs = subs.stream()
                .sorted(Comparator.comparing(Subscription::getRenewalDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());

        model.addAttribute("subscriptions", sortedSubs);
        model.addAttribute("totalSubs", subs.size());
        model.addAttribute("totalSpending", totalSpending);
        model.addAttribute("budgetLimit", budgetLimit);
        model.addAttribute("usagePercentage", displayPercentage);
        model.addAttribute("isLimitExceeded", usagePercentage >= 80);
        
        model.addAttribute("chartLabels", List.of("Jan", "Feb", "Mar", "Apr", "Mei"));
        model.addAttribute("chartData", List.of(150000.0, 180000.0, 200000.0, 250000.0, totalSpending));
    }

    // --- INNER CLASSES ---
    public static class ServiceCatalog {
        private String name;
        private String imageUrl;
        private List<Plan> plans;

        public ServiceCatalog(String name, String imageUrl, List<Plan> plans) {
            this.name = name;
            this.imageUrl = imageUrl;
            this.plans = plans;
        }
        public String getName() { return name; }
        public String getImageUrl() { return imageUrl; }
        public List<Plan> getPlans() { return plans; }
    }

    public static class Plan {
        private String level;
        private double price;
        private int days;

        public Plan(String level, double price, int days) {
            this.level = level;
            this.price = price;
            this.days = days;
        }
        public String getLevel() { return level; }
        public double getPrice() { return price; }
        public int getDays() { return days; }
    }
}
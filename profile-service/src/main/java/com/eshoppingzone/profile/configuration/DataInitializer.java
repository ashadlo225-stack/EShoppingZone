package com.eshoppingzone.profile.configuration;

import com.eshoppingzone.profile.entity.AccountStatus;
import com.eshoppingzone.profile.entity.Address;
import com.eshoppingzone.profile.entity.ApprovalStatus;
import com.eshoppingzone.profile.entity.Role;
import com.eshoppingzone.profile.entity.UserProfile;
import com.eshoppingzone.profile.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    /** true: create the demo customers, merchant, delivery agent and admins. false: only bootstrap one admin. */
    @Value("${app.seed-demo-data:true}")
    private boolean seedDemoData;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (!seedDemoData) {
            bootstrapAdminOnly();
            return;
        }
        if (profileRepository.count() == 0) {
            log.info("Seeding initial user profiles...");

            // Customer 1
            UserProfile customer1 = UserProfile.builder()
                    .fullName("Alice Johnson")
                    .email("customer1@example.com")
                    .mobileNumber(9876543210L)
                    .password(passwordEncoder.encode("password123"))
                    .role(Role.CUSTOMER)
                    .gender("Female")
                    .dateOfBirth(LocalDate.of(1995, 5, 15))
                    .about("Tech enthusiast and avid reader.")
                    .image("https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150")
                    .build();

            Address addr1 = Address.builder()
                    .houseNumber("42A")
                    .streetName("Green Park Road")
                    .colonyName("Cyber Hills")
                    .city("Bangalore")
                    .state("Karnataka")
                    .pincode("560001")
                    .build();
            customer1.addAddress(addr1);
            profileRepository.save(customer1);

            // Customer 2
            UserProfile customer2 = UserProfile.builder()
                    .fullName("Bob Smith")
                    .email("customer2@example.com")
                    .mobileNumber(9876543211L)
                    .password(passwordEncoder.encode("password123"))
                    .role(Role.CUSTOMER)
                    .gender("Male")
                    .dateOfBirth(LocalDate.of(1990, 8, 22))
                    .about("Fashion lover and home chef.")
                    .image("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150")
                    .build();

            Address addr2 = Address.builder()
                    .houseNumber("108")
                    .streetName("Rose Avenue")
                    .colonyName("Silver Springs")
                    .city("Mumbai")
                    .state("Maharashtra")
                    .pincode("400001")
                    .build();
            customer2.addAddress(addr2);
            profileRepository.save(customer2);

            // Merchant
            UserProfile merchant = UserProfile.builder()
                    .fullName("Apex Merchant Hub")
                    .email("merchant@example.com")
                    .mobileNumber(9876543212L)
                    .password(passwordEncoder.encode("merchant123"))
                    .role(Role.MERCHANT)
                    .gender("Other")
                    .dateOfBirth(LocalDate.of(1985, 3, 10))
                    .about("Official authorized supplier of premium consumer electronics and lifestyle goods.")
                    .image("https://images.unsplash.com/photo-1560250097-0b93528c311a?w=150")
                    .build();
            profileRepository.save(merchant);

            // Delivery Agent
            UserProfile deliveryAgent = UserProfile.builder()
                    .fullName("David Express")
                    .email("delivery@example.com")
                    .mobileNumber(9876543213L)
                    .password(passwordEncoder.encode("delivery123"))
                    .role(Role.DELIVERY_AGENT)
                    .gender("Male")
                    .dateOfBirth(LocalDate.of(1998, 11, 5))
                    .about("Lead Delivery Partner for EShoppingZone Priority Logistics.")
                    .image("https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150")
                    .build();
            profileRepository.save(deliveryAgent);

            // Administrator 1
            UserProfile admin = UserProfile.builder()
                    .fullName("Chief Administrator")
                    .email("admin@eshoppingzone.com")
                    .mobileNumber(9876543216L)
                    .password(passwordEncoder.encode(adminPassword.isBlank() ? "admin123" : adminPassword))
                    .role(Role.ADMIN)
                    .accountStatus(AccountStatus.ACTIVE)
                    .approvalStatus(ApprovalStatus.APPROVED)
                    .gender("Female")
                    .dateOfBirth(LocalDate.of(1988, 4, 12))
                    .about("Chief Executive System Administrator with marketplace-wide control.")
                    .image("https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150")
                    .build();
            profileRepository.save(admin);

            // Administrator 2
            UserProfile admin2 = UserProfile.builder()
                    .fullName("Sarah Admin (Super User)")
                    .email("admin@example.com")
                    .mobileNumber(9876543215L)
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .accountStatus(AccountStatus.ACTIVE)
                    .approvalStatus(ApprovalStatus.APPROVED)
                    .gender("Female")
                    .dateOfBirth(LocalDate.of(1990, 5, 20))
                    .about("System Administrator.")
                    .image("https://images.unsplash.com/photo-1580489944761-15a19d654956?w=150")
                    .build();
            profileRepository.save(admin2);

            log.info("User profiles seeded successfully: 2 Customers, 1 Merchant, 1 Delivery Agent, 2 Admins.");
        } else {
            if (!profileRepository.existsByEmail("admin@eshoppingzone.com")) {
                UserProfile admin = UserProfile.builder()
                        .fullName("Chief Administrator")
                        .email("admin@eshoppingzone.com")
                        .mobileNumber(9876543216L)
                        .password(passwordEncoder.encode(adminPassword.isBlank() ? "admin123" : adminPassword))
                        .role(Role.ADMIN)
                        .accountStatus(AccountStatus.ACTIVE)
                        .approvalStatus(ApprovalStatus.APPROVED)
                        .gender("Female")
                        .dateOfBirth(LocalDate.of(1988, 4, 12))
                        .about("Chief Executive System Administrator with marketplace-wide control.")
                        .image("https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150")
                        .build();
                profileRepository.save(admin);
                log.info("Admin user profile seeded: admin@eshoppingzone.com");
            }
            if (!profileRepository.existsByEmail("admin@example.com")) {
                UserProfile admin2 = UserProfile.builder()
                        .fullName("Sarah Admin (Super User)")
                        .email("admin@example.com")
                        .mobileNumber(9876543215L)
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .accountStatus(AccountStatus.ACTIVE)
                        .approvalStatus(ApprovalStatus.APPROVED)
                        .gender("Female")
                        .dateOfBirth(LocalDate.of(1990, 5, 20))
                        .about("System Administrator.")
                        .image("https://images.unsplash.com/photo-1580489944761-15a19d654956?w=150")
                        .build();
                profileRepository.save(admin2);
                log.info("Admin user profile seeded: admin@example.com");
            }
        }
    }

    /**
     * Production-style start (app.seed-demo-data=false): no demo accounts with well-known passwords.
     * The single admin is created from ADMIN_PASSWORD, which must be set and reasonably strong.
     */
    private void bootstrapAdminOnly() {
        log.info("Demo data seeding is disabled (app.seed-demo-data=false)");
        if (profileRepository.existsByEmail("admin@eshoppingzone.com")) {
            return;
        }
        if (adminPassword.length() < 8) {
            log.warn("No admin account created: set ADMIN_PASSWORD (at least 8 characters) to bootstrap the first administrator.");
            return;
        }
        profileRepository.save(UserProfile.builder()
                .fullName("Chief Administrator")
                .email("admin@eshoppingzone.com")
                .mobileNumber(9876543216L)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .accountStatus(AccountStatus.ACTIVE)
                .approvalStatus(ApprovalStatus.APPROVED)
                .about("Platform administrator.")
                .build());
        log.info("Bootstrap admin created: admin@eshoppingzone.com");
    }
}

package com.project.civic.config;

import com.project.civic.dto.*;
import com.project.civic.entity.*;
import com.project.civic.repository.UserRepository;
import com.project.civic.service.ComplaintService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first administrator and (optionally) demo citizens + sample complaints. */
@Component
public class DataSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final ComplaintService service;
    @Value("${app.admin.email}") private String adminEmail;
    @Value("${app.admin.password}") private String adminPassword;
    @Value("${app.admin.name}") private String adminName;
    @Value("${app.seed-demo-data}") private boolean seedDemo;

    public DataSeeder(UserRepository users, PasswordEncoder encoder, ComplaintService service) {
        this.users = users; this.encoder = encoder; this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        User admin = users.findByEmailIgnoreCase(adminEmail).orElseGet(() -> {
            log.info("Creating administrator account {}", adminEmail);
            return users.save(newUser(adminName, adminEmail, adminPassword, Role.ADMIN));
        });
        if (!seedDemo || users.existsByEmailIgnoreCase("demo@citizen.com")) return;

        User citizen = users.save(newUser("Anita Kumari", "demo@citizen.com", "Citizen@123", Role.CITIZEN));
        User other = users.save(newUser("Rahul Singh", "rahul@citizen.com", "Citizen@123", Role.CITIZEN));
        log.info("Seeding demo data (demo@citizen.com / Citizen@123)");

        var c1 = add(citizen, Category.POTHOLE, "Large pothole near Albert Ekka Chowk", "Deep pothole in the middle of the road causing accidents for two-wheelers, especially at night.", "Albert Ekka Chowk, Ranchi");
        var c2 = add(citizen, Category.GARBAGE, "Garbage overflowing at market lane", "The community bin has not been cleared for a week. Foul smell and stray animals.", "Main Road Market, Ranchi");
        var c3 = add(citizen, Category.STREETLIGHT, "Streetlights not working on Harmu Road", "Three consecutive streetlights are off since last Monday; the stretch is completely dark.", "Harmu Road, Ranchi");
        var c4 = add(other, Category.WATER_LEAKAGE, "Water pipeline leaking at Kanke Road", "Drinking water pipeline is leaking continuously and flooding the footpath.", "Kanke Road, Ranchi");
        add(other, Category.DRAINAGE, "Blocked drain causing waterlogging", "Drain is choked with plastic waste; water enters shops after light rain.", "Lalpur Chowk, Ranchi");
        add(other, Category.SANITATION, "Public toilet not maintained", "The public toilet near the bus stand has no water supply and is unclean.", "Birsa Chowk Bus Stand, Ranchi");

        service.updateStatus(c1.id(), admin.getId(), new StatusUpdateRequest(Status.UNDER_REVIEW, "Complaint verified. Forwarded to the Roads department."));
        service.updateStatus(c1.id(), admin.getId(), new StatusUpdateRequest(Status.IN_PROGRESS, "Repair crew assigned; work scheduled within 48 hours."));
        service.updateStatus(c2.id(), admin.getId(), new StatusUpdateRequest(Status.RESOLVED, "Bin cleared and additional pickup scheduled."));
        service.updateStatus(c3.id(), admin.getId(), new StatusUpdateRequest(Status.UNDER_REVIEW, "Electrical wing has been informed."));
        service.updateStatus(c4.id(), admin.getId(), new StatusUpdateRequest(Status.REJECTED, "Pipeline belongs to a private society; please contact the society office."));
    }

    private ComplaintDto add(User u, Category cat, String title, String desc, String loc) {
        ComplaintForm f = new ComplaintForm();
        f.setCategory(cat); f.setTitle(title); f.setDescription(desc); f.setLocation(loc);
        return service.create(u.getId(), f);
    }

    private User newUser(String name, String email, String pw, Role role) {
        User u = new User();
        u.setName(name); u.setEmail(email.toLowerCase()); u.setPasswordHash(encoder.encode(pw)); u.setRole(role);
        return u;
    }
}

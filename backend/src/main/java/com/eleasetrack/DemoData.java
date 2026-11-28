package com.eleasetrack;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.eleasetrack.entity.User;
import com.eleasetrack.repository.UserRepository;

/**
 * Creates the landlord's login when the database is empty, so someone can sign in.
 * A CommandLineRunner's run() is called once when the backend starts.
 * Everything else (properties, tenants, payments) is added through the app.
 *
 * Login it creates:  admin / admin123
 */
@Component
public class DemoData implements CommandLineRunner {

    private final UserRepository users;

    public DemoData(UserRepository users) {
        this.users = users;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return; // there's already a login, leave it alone
        }

        User admin = new User();
        admin.username = "admin";
        admin.password = "admin123";
        admin.role = "ADMIN";
        users.save(admin);
    }
}

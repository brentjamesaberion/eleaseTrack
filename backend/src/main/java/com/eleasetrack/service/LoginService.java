package com.eleasetrack.service;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.eleasetrack.entity.Tenant;
import com.eleasetrack.entity.User;
import com.eleasetrack.repository.TenantRepository;
import com.eleasetrack.repository.UserRepository;

/**
 * Login, demo style: no tokens, no encryption.
 * The landlord's login (admin / admin123) is built into the code, so it always works,
 * even on an empty database. Tenant logins are looked up in the "users" table.
 */
@Service
public class LoginService {

    private final UserRepository users;
    private final TenantRepository tenants;

    public LoginService(UserRepository users, TenantRepository tenants) {
        this.users = users;
        this.tenants = tenants;
    }

    /**
     * Gives back {"role":"ADMIN", "name":"Landlord"}
     *         or {"role":"TENANT", "name":"Ana Villanueva", "tenantId": 1}
     */
    public Map<String, Object> login(String username, String password) {
        // The landlord: always there, not saved in the database.
        if (username.equals("admin") && password.equals("admin123")) {
            return Map.of("role", "ADMIN", "name", "Landlord");
        }

        // A tenant: look them up in the "users" table.
        User user = users.findByUsername(username.trim().toLowerCase()).orElse(null);
        if (user == null || !password.equals(user.password)) {
            // Sends back status 401 with {"detail": "Wrong username or password"}
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password");
        }

        Tenant tenant = tenants.findById(user.tenantId).orElse(null);
        return Map.of("role", "TENANT", "name", tenant.fullName, "tenantId", tenant.id);
    }
}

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
 * Login, demo style: no tokens, no encryption. We look the username up in the "users" table,
 * compare the password and tell the frontend who this is. The frontend remembers it.
 * (The landlord's account admin/admin123 is created by DemoData.)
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
        User user = users.findByUsername(username.trim().toLowerCase()).orElse(null);
        if (user == null || !password.equals(user.password)) {
            // Sends back status 401 with {"detail": "Wrong username or password"}
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password");
        }

        if (user.role.equals("ADMIN")) {
            return Map.of("role", "ADMIN", "name", "Landlord");
        }

        Tenant tenant = tenants.findById(user.tenantId).orElseThrow();
        if (tenant.status.equals("MOVED_OUT")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "This tenant has moved out");
        }
        return Map.of("role", "TENANT", "name", tenant.fullName, "tenantId", tenant.id);
    }
}

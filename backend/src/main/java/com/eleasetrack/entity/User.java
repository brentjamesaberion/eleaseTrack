package com.eleasetrack.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One login. The landlord is a user with role "ADMIN"; each tenant who may sign in has a
 * user with role "TENANT" and their tenantId.
 *
 * @Table(name = "users") because "user" is a reserved word in some databases.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true) // the database refuses two users with the same username
    public String username;

    // Plain text: this is a demo, no security. Never sent back in JSON.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String password;

    public String role;    // "ADMIN" or "TENANT"
    public Long tenantId;  // only for tenants
}

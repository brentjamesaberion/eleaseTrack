package com.eleasetrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eleasetrack.entity.Tenant;

/**
 * Reads and writes the "tenant" table.
 *
 * It looks empty, but "extends JpaRepository<Tenant, Long>" gives it these methods for free.
 * We never write the SQL: Spring (Hibernate) writes it for us. Tenant = the table, Long = the id's type.
 *
 *   Java (used in TenantService)        SQL that MySQL actually runs
 *   ---------------------------------   ------------------------------------------------------------
 *   tenants.findAll()                   select * from tenant
 *   tenants.findById(5)                 select * from tenant where id = 5
 *   tenants.save(newTenant)  (no id)    insert into tenant (full_name, phone, status) values (?, ?, ?)
 *   tenants.save(oldTenant)  (has id)   update tenant set full_name = ?, phone = ?, status = ? where id = ?
 *   tenants.delete(tenant)              delete from tenant where id = ?
 *
 * The "?" are filled in with the real values, e.g. ('Ana Reyes', '0917 123 4567', 'ACTIVE').
 *
 * Want to watch it happen? Add spring.jpa.show-sql=true to application.properties and every
 * statement is printed in the backend terminal. Add a tenant and look for lines starting with
 * "Hibernate:".
 */
public interface TenantRepository extends JpaRepository<Tenant, Long> {
}

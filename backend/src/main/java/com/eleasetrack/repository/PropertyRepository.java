package com.eleasetrack.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eleasetrack.entity.Property;

/**
 * We only write this interface. Spring creates the code for us, so we get
 * findAll(), findById(id), save(property), count() ... for free.
 */
public interface PropertyRepository extends JpaRepository<Property, Long> {

    // SELECT * FROM property ORDER BY property_code
    List<Property> findAllByOrderByPropertyCode();

    boolean existsByPropertyCode(String propertyCode);
}

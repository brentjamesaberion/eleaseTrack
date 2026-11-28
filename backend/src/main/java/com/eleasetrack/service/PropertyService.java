package com.eleasetrack.service;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.eleasetrack.entity.Property;
import com.eleasetrack.repository.PropertyRepository;

/**
 * The rules about properties.
 *
 * @Service tells Spring "make one object of this class and give it to whoever needs it"
 * (here: PropertyController). The controller handles the web part; this class does the work.
 */
@Service
public class PropertyService {

    private final PropertyRepository properties;

    public PropertyService(PropertyRepository properties) {
        this.properties = properties;
    }

    public List<Property> getAllProperties() {
        return properties.findAllByOrderByPropertyCode();
    }

    public Property addProperty(Property property) {
        // Check everything first, save last.
        if (property.propertyCode == null || property.propertyCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the property code");
        }
        property.propertyCode = property.propertyCode.trim().toUpperCase(); // "a5" -> "A5"
        if (properties.existsByPropertyCode(property.propertyCode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "There is already a property " + property.propertyCode);
        }
        if (!Set.of("COMMERCIAL", "APARTMENT").contains(property.propertyType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose commercial or apartment");
        }

        property.status = "VACANT"; // rule: a new property has nobody in it
        property.tenantId = null;
        property.tenantName = null;
        return properties.save(property); // INSERT INTO property ... (save() also fills in property.id)
    }
}

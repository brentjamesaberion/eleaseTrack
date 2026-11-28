package com.eleasetrack.service;

import java.util.List;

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
    private final UtilityService utilityService; // to give each new property its utility meters

    public PropertyService(PropertyRepository properties, UtilityService utilityService) {
        this.properties = properties;
        this.utilityService = utilityService;
    }

    public List<Property> getAllProperties() {
        return properties.findAllByOrderByPropertyCode();
    }

    public Property addProperty(Property property) {
        property.propertyCode = property.propertyCode.trim().toUpperCase(); // "a5" -> "A5"

        // Rule: two properties can't have the same code.
        if (properties.existsByPropertyCode(property.propertyCode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "There is already a property " + property.propertyCode);
        }

        property.status = "VACANT"; // rule: a new property has nobody in it
        property.tenantId = null;
        property.tenantName = null;
        property = properties.save(property); // INSERT INTO property ... (save() also fills in property.id)
        utilityService.addMeters(property); // one water + one electric meter (Feature 3)
        return property;
    }
}

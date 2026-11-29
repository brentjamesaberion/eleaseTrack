package com.eleasetrack.service;

import java.util.List;

import org.springframework.stereotype.Service;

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

    /** Adds a property. No checks: it's a demo, so we trust that the form was filled in correctly. */
    public Property addProperty(Property property) {
        property.status = "VACANT"; // rule: a new property has nobody in it
        property.tenantId = null;
        property.tenantName = null;
        property = properties.save(property); // INSERT INTO property ... (save() also fills in property.id)
        utilityService.addMeters(property); // one water + one electric meter (Feature 3)
        return property;
    }
}

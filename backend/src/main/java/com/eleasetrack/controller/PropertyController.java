package com.eleasetrack.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.eleasetrack.entity.Property;
import com.eleasetrack.service.PropertyService;

/**
 * @RestController = every method here answers an HTTP request and its return value
 * is sent back to the browser as JSON.
 *
 * A controller only does the WEB part (URLs, JSON in and out).
 * The real work is done by the service.
 */
@RestController
public class PropertyController {

    private final PropertyService propertyService;

    // Spring sees this constructor and hands us the service automatically.
    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    /** GET /api/properties  -> list of all properties */
    @GetMapping("/api/properties")
    public List<Property> getProperties() {
        return propertyService.getAllProperties();
    }

    /** POST /api/properties  body: {"propertyCode":"A5", "propertyType":"APARTMENT", "description":"", "defaultRent":5000} */
    @PostMapping("/api/properties")
    public Property addProperty(@RequestBody Property property) {
        // @RequestBody turned the JSON into a Property object for us.
        return propertyService.addProperty(property);
    }
}

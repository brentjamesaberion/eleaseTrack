package com.eleasetrack.controller;

import java.util.Base64;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/**
 * Screenshots are saved as text: "data:image/png;base64,iVBORw0...".
 * This turns that text back into a real picture, so the frontend can simply write
 * <img src="/api/payments/7/proof" />.  Used by PaymentController and UtilityController.
 */
public class ProofImage {

    public static ResponseEntity<byte[]> toResponse(String dataUrl) {
        if (dataUrl == null || dataUrl.isEmpty()) {
            return ResponseEntity.notFound().build(); // 404: no picture
        }
        String[] parts = dataUrl.split(",", 2);                            // ["data:image/png;base64", "iVBORw0..."]
        String type = parts[0].replace("data:", "").replace(";base64", ""); // "image/png"
        byte[] bytes = Base64.getDecoder().decode(parts[1]);               // text back into picture bytes
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(type)).body(bytes);
    }
}

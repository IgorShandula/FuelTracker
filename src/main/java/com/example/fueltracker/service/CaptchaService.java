package com.example.fueltracker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class CaptchaService {

    @Value("${app.recaptcha.secret:}")
    private String secret;

    @Value("${app.recaptcha.threshold:0.5}")
    private double threshold;

    private static final String VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

    // form field names
    private static final String FIELD_SECRET = "secret";
    private static final String FIELD_RESPONSE = "response";
    private static final String FIELD_REMOTEIP = "remoteip";

    private final RestTemplate restTemplate;

    public CaptchaService(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();
    }

    public boolean verify(String token, String remoteIp) {
        if (isBlank(secret) || isBlank(token)) {
            return false;
        }

        RecaptchaResponse resp = postVerify(token, remoteIp);
        if (resp == null) return false;

        return Boolean.TRUE.equals(resp.success)
                && resp.score != null
                && resp.score >= threshold;
    }

    private RecaptchaResponse postVerify(String token, String remoteIp) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add(FIELD_SECRET, secret);
        form.add(FIELD_RESPONSE, token);
        if (!isBlank(remoteIp)) {
            form.add(FIELD_REMOTEIP, remoteIp);
        }

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(form, headers);
        try {
            return restTemplate.postForObject(VERIFY_URL, request, RecaptchaResponse.class);
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    // Typed DTO for the reCAPTCHA response to avoid unchecked casts
    public static class RecaptchaResponse {
        public Boolean success;
        public Double score;
        public String action;
        public String challenge_ts;
        public String hostname;
        public List<String> error_codes;
    }
}

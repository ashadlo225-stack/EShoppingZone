package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.service.OAuthLoginService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;

/**
 * "Continue with Google": standard OAuth 2.0 authorization-code flow.
 * The profile is only trusted when Google reports the email as verified.
 */
@Controller
@RequiredArgsConstructor
public class GoogleOAuthController {

    private static final Logger log = LoggerFactory.getLogger(GoogleOAuthController.class);

    private static final String STATE_KEY = "GOOGLE_OAUTH_STATE";
    private static final String REDIRECT_KEY = "GOOGLE_OAUTH_REDIRECT";

    private final OAuthLoginService oAuthLoginService;
    private final RestTemplate restTemplate;

    @Value("${app.oauth.google.client-id:}")
    private String clientId;

    @Value("${app.oauth.google.client-secret:}")
    private String clientSecret;

    @Value("${app.frontend-url:http://localhost:8080}")
    private String appBaseUrl;

    private boolean isConfigured() {
        return clientId != null && !clientId.isBlank() && clientSecret != null && !clientSecret.isBlank();
    }

    @GetMapping("/oauth2/authorization/google")
    public String initiateGoogleLogin(@RequestParam(required = false) String redirect,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {
        if (!isConfigured()) {
            log.warn("Google sign-in requested but GOOGLE_CLIENT_ID / GOOGLE_CLIENT_SECRET are not set");
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Google sign-in is not configured on this server yet. Please use email and password.");
            return "redirect:/login";
        }

        byte[] bytes = new byte[18];
        new SecureRandom().nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(STATE_KEY, state);
        if (OAuthLoginService.isSafeLocalPath(redirect)) {
            session.setAttribute(REDIRECT_KEY, redirect);
        }

        String url = "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=" + enc(clientId)
                + "&redirect_uri=" + enc(callbackUrl())
                + "&response_type=code"
                + "&scope=" + enc("openid email profile")
                + "&state=" + enc(state)
                + "&prompt=select_account";
        return "redirect:" + url;
    }

    @GetMapping("/oauth2/callback/google")
    @SuppressWarnings("unchecked")
    public String handleGoogleCallback(@RequestParam(required = false) String code,
                                       @RequestParam(required = false) String state,
                                       @RequestParam(required = false) String error,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        String expectedState = (String) session.getAttribute(STATE_KEY);
        String redirect = (String) session.getAttribute(REDIRECT_KEY);
        session.removeAttribute(STATE_KEY);
        session.removeAttribute(REDIRECT_KEY);

        if (error != null) {
            log.warn("Google OAuth authorization error: {}", error);
            redirectAttributes.addFlashAttribute("errorMsg", "Google sign-in was cancelled.");
            return "redirect:/login";
        }
        if (code == null || code.isBlank() || expectedState == null || !expectedState.equals(state)) {
            redirectAttributes.addFlashAttribute("errorMsg", "Google sign-in could not be verified. Please try again.");
            return "redirect:/login";
        }

        try {
            // 1. Exchange the one-time code for an access token
            HttpHeaders tokenHeaders = new HttpHeaders();
            tokenHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("code", code);
            params.add("client_id", clientId);
            params.add("client_secret", clientSecret);
            params.add("redirect_uri", callbackUrl());
            params.add("grant_type", "authorization_code");

            Map<String, Object> token = restTemplate.postForObject(
                    "https://oauth2.googleapis.com/token", new HttpEntity<>(params, tokenHeaders), Map.class);
            if (token == null || token.get("access_token") == null) {
                redirectAttributes.addFlashAttribute("errorMsg", "Google did not return an access token.");
                return "redirect:/login";
            }

            // 2. Read the signed-in Google profile
            HttpHeaders userHeaders = new HttpHeaders();
            userHeaders.setBearerAuth((String) token.get("access_token"));
            ResponseEntity<Map> userResp = restTemplate.exchange(
                    "https://openidconnect.googleapis.com/v1/userinfo", HttpMethod.GET, new HttpEntity<>(userHeaders), Map.class);
            Map<String, Object> user = userResp.getBody();

            String email = user == null ? null : (String) user.get("email");
            boolean verified = user != null && Boolean.TRUE.equals(user.get("email_verified"));
            if (email == null || email.isBlank() || !verified) {
                redirectAttributes.addFlashAttribute("errorMsg", "Your Google account has no verified email address.");
                return "redirect:/login";
            }

            String name = (String) user.get("name");
            if (name == null || name.isBlank()) {
                name = email.substring(0, email.indexOf('@'));
            }
            return oAuthLoginService.completeLogin("Google", email.trim().toLowerCase(), name,
                    (String) user.get("picture"), null, redirect, redirectAttributes);
        } catch (Exception e) {
            log.error("Error during Google OAuth callback: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMsg", "Google sign-in failed. Please try again.");
            return "redirect:/login";
        }
    }

    private String callbackUrl() {
        return appBaseUrl + "/oauth2/callback/google";
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

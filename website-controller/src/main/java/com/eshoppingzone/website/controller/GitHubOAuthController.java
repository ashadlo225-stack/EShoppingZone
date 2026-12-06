package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.service.OAuthLoginService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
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
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class GitHubOAuthController {

    private static final Logger log = LoggerFactory.getLogger(GitHubOAuthController.class);

    private static final String STATE_KEY = "GITHUB_OAUTH_STATE";
    private static final String REDIRECT_KEY = "GITHUB_OAUTH_REDIRECT";

    private final OAuthLoginService oAuthLoginService;
    private final RestTemplate restTemplate;

    @Value("${app.oauth.github.client-id:}")
    private String clientId;

    @Value("${app.oauth.github.client-secret:}")
    private String clientSecret;

    /** Local-development shortcut: signs in a fake GitHub user when no GitHub app is configured. Never enable in production. */
    @Value("${app.oauth.demo-mode:false}")
    private boolean demoMode;

    @Value("${app.frontend-url:http://localhost:8080}")
    private String appBaseUrl;

    private boolean isConfigured() {
        return clientId != null && !clientId.isBlank() && clientSecret != null && !clientSecret.isBlank();
    }

    @GetMapping("/oauth2/authorization/github")
    public String initiateGitHubLogin(
            @RequestParam(required = false) String redirect,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isConfigured()) {
            if (demoMode) {
                log.warn("GitHub OAuth is not configured; signing in the demo GitHub user (app.oauth.demo-mode=true)");
                return oAuthLoginService.completeLogin("GitHub", "octocat@github.com",
                        "GitHub Developer (Octocat)",
                        "https://avatars.githubusercontent.com/u/583231?v=4",
                        "Demo user signed in via GitHub.", redirect, redirectAttributes);
            }
            redirectAttributes.addFlashAttribute("errorMsg",
                    "GitHub sign-in is not configured on this server yet. Please use email and password.");
            return "redirect:/login";
        }

        byte[] bytes = new byte[18];
        new SecureRandom().nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(STATE_KEY, state);
        if (OAuthLoginService.isSafeLocalPath(redirect)) {
            session.setAttribute(REDIRECT_KEY, redirect);
        }

        String githubAuthUrl = "https://github.com/login/oauth/authorize"
                + "?client_id=" + URLEncoder.encode(clientId, StandardCharsets.UTF_8)
                + "&scope=user:email,read:user"
                + "&state=" + URLEncoder.encode(state, StandardCharsets.UTF_8)
                + "&redirect_uri=" + URLEncoder.encode(appBaseUrl + "/oauth2/callback/github", StandardCharsets.UTF_8);
        return "redirect:" + githubAuthUrl;
    }

    @GetMapping("/oauth2/callback/github")
    @SuppressWarnings({"rawtypes", "unchecked"})
    public String handleGitHubCallback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String expectedState = (String) session.getAttribute(STATE_KEY);
        String redirect = (String) session.getAttribute(REDIRECT_KEY);
        session.removeAttribute(STATE_KEY);
        session.removeAttribute(REDIRECT_KEY);

        if (error != null) {
            log.warn("GitHub OAuth authorization error: {}", error);
            redirectAttributes.addFlashAttribute("errorMsg", "GitHub sign-in was cancelled or encountered an error.");
            return "redirect:/login";
        }

        if (code == null || code.isBlank() || expectedState == null || !expectedState.equals(state)) {
            redirectAttributes.addFlashAttribute("errorMsg", "GitHub sign-in could not be verified. Please try again.");
            return "redirect:/login";
        }

        try {
            // 1. Exchange code for access token
            HttpHeaders tokenHeaders = new HttpHeaders();
            tokenHeaders.setAccept(List.of(MediaType.APPLICATION_JSON));
            tokenHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> tokenParams = new LinkedMultiValueMap<>();
            tokenParams.add("client_id", clientId);
            tokenParams.add("client_secret", clientSecret);
            tokenParams.add("code", code);
            tokenParams.add("redirect_uri", appBaseUrl + "/oauth2/callback/github");

            ResponseEntity<Map> tokenResponse = restTemplate.postForEntity(
                    "https://github.com/login/oauth/access_token",
                    new HttpEntity<>(tokenParams, tokenHeaders),
                    Map.class);

            Map tokenBody = tokenResponse.getBody();
            if (tokenBody == null || !tokenBody.containsKey("access_token")) {
                log.error("Failed to retrieve access token from GitHub: {}", tokenBody);
                redirectAttributes.addFlashAttribute("errorMsg", "Unable to authenticate with GitHub. Please check OAuth credentials.");
                return "redirect:/login";
            }

            // 2. Fetch GitHub User Profile
            HttpHeaders userHeaders = new HttpHeaders();
            userHeaders.setBearerAuth((String) tokenBody.get("access_token"));
            userHeaders.set("User-Agent", "EShoppingZone-App");
            HttpEntity<Void> userRequest = new HttpEntity<>(userHeaders);

            Map userMap = restTemplate.exchange("https://api.github.com/user", HttpMethod.GET, userRequest, Map.class).getBody();
            if (userMap == null) {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed to retrieve user profile from GitHub.");
                return "redirect:/login";
            }

            String githubLogin = (String) userMap.get("login");
            String githubName = (String) userMap.get("name");
            if (githubName == null || githubName.isBlank()) {
                githubName = githubLogin;
            }

            // 3. Only a verified primary email may identify the account
            String email = findVerifiedPrimaryEmail(userRequest);
            if (email == null) {
                redirectAttributes.addFlashAttribute("errorMsg",
                        "Your GitHub account has no verified primary email. Please verify one on GitHub and try again.");
                return "redirect:/login";
            }

            return oAuthLoginService.completeLogin("GitHub", email.trim().toLowerCase(), githubName,
                    (String) userMap.get("avatar_url"), (String) userMap.get("bio"), redirect, redirectAttributes);

        } catch (Exception e) {
            log.error("Error during GitHub OAuth callback: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMsg", "GitHub sign-in failed. Please try again.");
            return "redirect:/login";
        }
    }

    private String findVerifiedPrimaryEmail(HttpEntity<Void> userRequest) {
        try {
            ResponseEntity<List<Map<String, Object>>> emailsResponse = restTemplate.exchange(
                    "https://api.github.com/user/emails", HttpMethod.GET, userRequest,
                    new ParameterizedTypeReference<>() {});
            List<Map<String, Object>> emails = emailsResponse.getBody();
            if (emails != null) {
                for (Map<String, Object> emailObj : emails) {
                    if (Boolean.TRUE.equals(emailObj.get("primary")) && Boolean.TRUE.equals(emailObj.get("verified"))) {
                        return (String) emailObj.get("email");
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Could not retrieve emails from GitHub: {}", e.getMessage());
        }
        return null;
    }
}

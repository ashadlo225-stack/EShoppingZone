package com.eshoppingzone.website.service;

import com.eshoppingzone.website.dto.UserSession;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WebSessionService {

    private final HttpSession httpSession;
    public static final String SESSION_USER_KEY = "LOGGED_IN_USER";

    public void setCurrentUser(UserSession userSession) {
        httpSession.setAttribute(SESSION_USER_KEY, userSession);
    }

    public UserSession getCurrentUser() {
        Object user = httpSession.getAttribute(SESSION_USER_KEY);
        if (user instanceof UserSession) {
            return (UserSession) user;
        }
        return null;
    }

    public boolean isLoggedIn() {
        UserSession user = getCurrentUser();
        return user != null && user.isLoggedIn();
    }

    public Long getCurrentProfileId() {
        UserSession user = getCurrentUser();
        return user != null ? user.getProfileId() : null;
    }

    public void logout() {
        httpSession.removeAttribute(SESSION_USER_KEY);
        httpSession.invalidate();
    }
}

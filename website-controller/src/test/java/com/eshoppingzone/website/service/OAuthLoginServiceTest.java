package com.eshoppingzone.website.service;

import com.eshoppingzone.website.client.ProfileClient;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.RegistrationRequest;
import com.eshoppingzone.website.dto.UserProfileDto;
import com.eshoppingzone.website.dto.UserSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OAuthLoginServiceTest {

    @Mock
    private ProfileClient profileClient;

    @Mock
    private WebSessionService sessionService;

    @InjectMocks
    private OAuthLoginService service;

    private UserProfileDto profile(String role) {
        UserProfileDto dto = new UserProfileDto();
        dto.setProfileId(7L);
        dto.setFullName("Asha Dev");
        dto.setEmail("asha@gmail.com");
        dto.setRole(role);
        return dto;
    }

    @Test
    @DisplayName("Existing customer signs in without a second registration")
    void existingUserIsLoggedIn() {
        when(profileClient.getProfileByEmail("asha@gmail.com")).thenReturn(ApiResponse.ok(profile("CUSTOMER")));

        String view = service.completeLogin("Google", "asha@gmail.com", "Asha Dev", null, null, null,
                new RedirectAttributesModelMap());

        assertEquals("redirect:/products", view);
        verify(profileClient, never()).register(any());
        ArgumentCaptor<UserSession> captor = ArgumentCaptor.forClass(UserSession.class);
        verify(sessionService).setCurrentUser(captor.capture());
        assertEquals(7L, captor.getValue().getProfileId());
        assertTrue(captor.getValue().getToken().startsWith("GOOGLE_OAUTH_SESSION_"));
    }

    @Test
    @DisplayName("Unknown email is registered as a customer, then logged in")
    void newUserIsRegistered() {
        when(profileClient.getProfileByEmail("asha@gmail.com")).thenThrow(new RuntimeException("404"));
        when(profileClient.register(any(RegistrationRequest.class))).thenReturn(ApiResponse.ok(profile("CUSTOMER")));

        String view = service.completeLogin("Google", "asha@gmail.com", "Asha Dev", "http://img", null, null,
                new RedirectAttributesModelMap());

        assertEquals("redirect:/products", view);
        ArgumentCaptor<RegistrationRequest> captor = ArgumentCaptor.forClass(RegistrationRequest.class);
        verify(profileClient).register(captor.capture());
        assertEquals("asha@gmail.com", captor.getValue().getEmail());
        assertEquals("Asha Dev", captor.getValue().getFullName());
        assertEquals("Signed in with Google", captor.getValue().getAbout());
    }

    @Test
    @DisplayName("Admins land on the admin console; a safe redirect wins over the role landing page")
    void landingPageDependsOnRoleAndRedirect() {
        when(profileClient.getProfileByEmail("asha@gmail.com")).thenReturn(ApiResponse.ok(profile("ADMIN")));

        assertEquals("redirect:/admin",
                service.completeLogin("Google", "asha@gmail.com", "Asha", null, null, null, new RedirectAttributesModelMap()));
        assertEquals("redirect:/wishlist",
                service.completeLogin("Google", "asha@gmail.com", "Asha", null, null, "/wishlist", new RedirectAttributesModelMap()));
    }

    @Test
    @DisplayName("Off-site redirect targets are ignored")
    void unsafeRedirectIsIgnored() {
        when(profileClient.getProfileByEmail("asha@gmail.com")).thenReturn(ApiResponse.ok(profile("CUSTOMER")));

        String view = service.completeLogin("Google", "asha@gmail.com", "Asha", null, null, "//evil.com",
                new RedirectAttributesModelMap());

        assertEquals("redirect:/products", view);
    }

    @Test
    @DisplayName("isSafeLocalPath accepts only same-site paths")
    void safePathRules() {
        assertTrue(OAuthLoginService.isSafeLocalPath("/orders/5"));
        assertFalse(OAuthLoginService.isSafeLocalPath("//evil.com"));
        assertFalse(OAuthLoginService.isSafeLocalPath("https://evil.com"));
        assertFalse(OAuthLoginService.isSafeLocalPath("/\\evil.com"));
        assertFalse(OAuthLoginService.isSafeLocalPath(null));
        assertFalse(OAuthLoginService.isSafeLocalPath("orders"));
    }
}

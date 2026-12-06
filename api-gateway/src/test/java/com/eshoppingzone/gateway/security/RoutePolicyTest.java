package com.eshoppingzone.gateway.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class RoutePolicyTest {

    @Test
    void loginAndRegistrationArePublic() {
        assertTrue(RoutePolicy.isPublic(HttpMethod.POST, "/api/auth/login"));
        assertTrue(RoutePolicy.isPublic(HttpMethod.POST, "/api/profiles/customer"));
    }

    @Test
    void catalogueReadsArePublicButWritesAreNot() {
        assertTrue(RoutePolicy.isPublic(HttpMethod.GET, "/api/products/5"));
        assertFalse(RoutePolicy.isPublic(HttpMethod.POST, "/api/products"));
        assertFalse(RoutePolicy.isPublic(HttpMethod.GET, "/api/orders/customer/1"));
    }

    @Test
    void adminDesksRequireAdmin() {
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", HttpMethod.GET, "/api/admin/orders"));
        assertFalse(RoutePolicy.isAllowed("MERCHANT", HttpMethod.GET, "/api/support/tickets/admin"));
        assertTrue(RoutePolicy.isAllowed("ROLE_ADMIN", HttpMethod.GET, "/api/admin/orders"));
    }

    @Test
    void couponManagementIsAdminOnlyButCheckoutValidationIsOpen() {
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", HttpMethod.POST, "/api/coupons"));
        assertFalse(RoutePolicy.isAllowed("MERCHANT", HttpMethod.DELETE, "/api/coupons/3"));
        assertTrue(RoutePolicy.isAllowed("CUSTOMER", HttpMethod.POST, "/api/coupons/validate"));
        assertTrue(RoutePolicy.isAllowed("CUSTOMER", HttpMethod.GET, "/api/coupons/available"));
        assertTrue(RoutePolicy.isAllowed("CUSTOMER", HttpMethod.POST, "/api/coupons/3/usage"));
    }

    @Test
    void catalogueWritesAreForMerchantsAndAdmins() {
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", HttpMethod.POST, "/api/products"));
        assertTrue(RoutePolicy.isAllowed("MERCHANT", HttpMethod.PUT, "/api/products/4"));
        assertTrue(RoutePolicy.isAllowed("CUSTOMER", HttpMethod.PUT, "/api/products/4/deduct-stock"));
    }

    @Test
    void customersCanOnlyUseTheirOwnIdInThePath() {
        // user 1 acting on user 1
        assertTrue(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/wallets/1"));
        assertTrue(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.POST, "/api/wallets/1/add-money"));
        assertTrue(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/orders/customer/1"));
        assertTrue(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.DELETE, "/api/wishlists/1/items/9"));

        // user 1 acting on user 2
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/wallets/2"));
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.POST, "/api/wallets/2/add-money"));
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/orders/customer/2"));
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/cart/2"));
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/carts/2/total"));
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/notifications/user/2"));
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/support/tickets/customer/2"));
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.PUT, "/api/profiles/2"));
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/profiles/2/addresses"));
    }

    @Test
    void adminIsNotRestrictedByOwnershipAndPartialIdsDoNotMatch() {
        assertTrue(RoutePolicy.isAllowed("ADMIN", "5", HttpMethod.GET, "/api/wallets/2"));
        // "/api/wallets/12" must not be treated as owned by user 1 just because it starts with "1"
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/wallets/12"));
    }

    @Test
    void merchantsMayReadButNotChangeAnotherProfile() {
        assertTrue(RoutePolicy.isAllowed("MERCHANT", "3", HttpMethod.GET, "/api/profiles/2"));
        assertFalse(RoutePolicy.isAllowed("MERCHANT", "3", HttpMethod.PUT, "/api/profiles/2"));
        assertFalse(RoutePolicy.isAllowed("MERCHANT", "3", HttpMethod.GET, "/api/wallets/2"));
        assertFalse(RoutePolicy.isAllowed("CUSTOMER", "1", HttpMethod.GET, "/api/profiles/2"));
    }

    @Test
    void jwtUtilAcceptsTokensSignedWithTheSharedSecret() {
        String secret = "unit-test-only-secret-not-used-anywhere-0123456789";
        String token = Jwts.builder()
                .subject("a@b.com").claim("profileId", 7).claim("role", "CUSTOMER")
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .compact();

        JwtUtil util = new JwtUtil(secret);

        assertTrue(util.parse(token).isPresent());
        assertTrue(new JwtUtil("a-completely-different-secret-of-32-chars!!").parse(token).isEmpty());
        assertTrue(util.parse("garbage").isEmpty());
    }
}

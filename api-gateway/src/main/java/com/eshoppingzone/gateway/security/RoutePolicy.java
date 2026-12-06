package com.eshoppingzone.gateway.security;

import org.springframework.http.HttpMethod;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Decides which requests need a token and which roles may call them. Pure functions so they are easy to test. */
public final class RoutePolicy {

    private RoutePolicy() {
    }

    /** True when the request can be served without a token. */
    public static boolean isPublic(HttpMethod method, String path) {
        if (path.startsWith("/api/auth/")
                || path.startsWith("/actuator")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/webjars")) {
            return true;
        }
        // Self registration of the three account types
        if (HttpMethod.POST.equals(method) && (path.equals("/api/profiles/customer")
                || path.equals("/api/profiles/merchant")
                || path.equals("/api/profiles/delivery"))) {
            return true;
        }
        // Anonymous visitors may browse the catalogue and read reviews, but not moderate anything.
        if (HttpMethod.GET.equals(method)) {
            return path.startsWith("/api/products")
                    || (path.startsWith("/api/reviews/product/"));
        }
        return false;
    }

    /**
     * Paths that carry a user id. Only that user (or an ADMIN) may use them, so one customer cannot read
     * another customer's wallet, cart, orders, wishlist, notifications, tickets or profile by changing the number.
     * Group 1 is the user id.
     */
    private static final List<Pattern> OWNED_PATHS = List.of(
            Pattern.compile("^/api/wallets/(\\d+)(/.*)?$"),
            Pattern.compile("^/api/carts?/(\\d+)(/.*)?$"),
            Pattern.compile("^/api/orders/customer/(\\d+)$"),
            Pattern.compile("^/api/orders/refunds/customer/(\\d+)$"),
            Pattern.compile("^/api/wishlists/(\\d+)(/.*)?$"),
            Pattern.compile("^/api/notifications/user/(\\d+)(/.*)?$"),
            Pattern.compile("^/api/support/tickets/customer/(\\d+)$"),
            Pattern.compile("^/api/profiles/(\\d+)(/.*)?$"));

    /** Merchants and delivery agents may read a customer profile (shown on orders), but not change it. */
    private static final Pattern PROFILE_READ = Pattern.compile("^/api/profiles/\\d+$");

    /**
     * Role rules plus the ownership rule above.
     *
     * @param userId the profileId from the verified token, as text
     */
    public static boolean isAllowed(String role, String userId, HttpMethod method, String path) {
        String r = role == null ? "" : role.toUpperCase(Locale.ROOT).replaceFirst("^ROLE_", "");
        if (!r.equals("ADMIN")) {
            for (Pattern p : OWNED_PATHS) {
                Matcher m = p.matcher(path);
                if (m.matches() && !m.group(1).equals(userId)) {
                    boolean profileLookup = HttpMethod.GET.equals(method) && PROFILE_READ.matcher(path).matches()
                            && (r.equals("MERCHANT") || r.equals("DELIVERY_AGENT"));
                    if (!profileLookup) {
                        return false;
                    }
                }
            }
        }
        return isAllowed(role, method, path);
    }

    /** True when the role may perform the request; call only for authenticated requests. */
    public static boolean isAllowed(String role, HttpMethod method, String path) {
        String r = role == null ? "" : role.toUpperCase(Locale.ROOT).replaceFirst("^ROLE_", "");

        // Back office: the admin desks, coupon management, report moderation and ticket admin.
        if (path.startsWith("/api/admin/")
                || path.startsWith("/api/support/tickets/admin")
                || path.startsWith("/api/reviews/reports/admin")
                || (path.matches("^/api/reviews/reports/\\d+/resolve$"))
                || (path.startsWith("/api/support/tickets/") && path.endsWith("/respond"))) {
            return r.equals("ADMIN");
        }
        if (path.startsWith("/api/coupons") && !isCouponRead(method, path)) {
            return r.equals("ADMIN");
        }
        // Catalogue changes belong to merchants and admins.
        if (path.startsWith("/api/products") && isWrite(method)) {
            return r.equals("ADMIN") || r.equals("MERCHANT") || isInternalCall(path);
        }
        return true;
    }

    private static boolean isCouponRead(HttpMethod method, String path) {
        // Customers validate and list available coupons at checkout.
        return path.equals("/api/coupons/validate")
                || (HttpMethod.GET.equals(method) && (path.equals("/api/coupons/available") || path.startsWith("/api/coupons/code/")))
                || path.matches("^/api/coupons/\\d+/usage$");
    }

    /** Stock and rating updates are issued by order-service and review-service on behalf of customers. */
    private static boolean isInternalCall(String path) {
        return path.matches("^/api/products/\\d+/(deduct-stock|add-stock|rating)$");
    }

    private static boolean isWrite(HttpMethod method) {
        return HttpMethod.POST.equals(method) || HttpMethod.PUT.equals(method)
                || HttpMethod.PATCH.equals(method) || HttpMethod.DELETE.equals(method);
    }
}

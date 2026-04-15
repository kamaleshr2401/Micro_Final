package com.urbanissue.tracker.util;
 
import com.urbanissue.tracker.security.UserDetailsImpl;

import org.springframework.security.core.Authentication;

import org.springframework.security.core.context.SecurityContextHolder;
 
public class SecurityUtils {
 
    private SecurityUtils() {}
 
    public static UserDetailsImpl getCurrentUser() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.getPrincipal() instanceof UserDetailsImpl) {

            return (UserDetailsImpl) auth.getPrincipal();

        }

        throw new RuntimeException("No authenticated user found");

    }
 
    public static Long getCurrentUserId() {

        return getCurrentUser().getId();

    }
 
    public static String getCurrentUserRole() {

        return getCurrentUser().getRole();

    }

}
 
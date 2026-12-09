package com.bachelorprojekt_backend.service;

import com.bachelorprojekt_backend.model.User;
import com.bachelorprojekt_backend.repository.UserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TenantAccessService {
    private final UserRepository userRepository;

    public TenantAccessService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UUID getCurrentTenantId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            throw new BadCredentialsException("Unauthenticated access");
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new BadCredentialsException("User not found"));
        if (user.getTenant() == null) {
            throw new BadCredentialsException("User has no tenant");
        }
        return user.getTenant().getId();
    }
}

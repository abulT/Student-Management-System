package com.sms.studentmanagement.service.impl;

import com.sms.studentmanagement.dto.AuthRequest;
import com.sms.studentmanagement.dto.AuthResponse;
import com.sms.studentmanagement.entity.Role;
import com.sms.studentmanagement.entity.User;
import com.sms.studentmanagement.exception.DuplicateResourceException;
import com.sms.studentmanagement.repository.UserRepository;
import com.sms.studentmanagement.security.CustomUserDetailsService;
import com.sms.studentmanagement.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sms.studentmanagement.service.AuthService;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public AuthResponse login(AuthRequest request) {
        String email = normalize(request.email());
        // Throws BadCredentialsException (-> 401) on failure
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        return buildResponse(userDetailsService.loadUserByUsername(email));
    }

    /** Public registration always creates a STUDENT; admins are never self-registered. */
    @Override
    @Transactional
    public AuthResponse register(AuthRequest request) {
        String email = normalize(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account already exists for email: " + email);
        }
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.STUDENT)
                .build();
        userRepository.save(user);
        return buildResponse(userDetailsService.loadUserByUsername(email));
    }

    private AuthResponse buildResponse(UserDetails userDetails) {
        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("ROLE_STUDENT");
        return new AuthResponse(
                jwtUtil.generateToken(userDetails),
                "Bearer",
                jwtUtil.getExpirationMs(),
                userDetails.getUsername(),
                role);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }
}

package com.ecommerce.service;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        String input = usernameOrEmail != null ? usernameOrEmail.trim() : "";
        
        if (input.isEmpty()) {
            throw new UsernameNotFoundException("Username/Email cannot be empty");
        }
        
        // Get all users and find case-insensitive match
        List<User> allUsers = userRepository.findAll();
        User user = null;
        
        for (User u : allUsers) {
            if (u.getEmail() != null && u.getEmail().equalsIgnoreCase(input)) {
                user = u;
                break;
            }
            if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(input)) {
                user = u;
                break;
            }
        }
        
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + usernameOrEmail);
        }

        // Get authorities from roles
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        String rolesStr = user.getRoles();
        
        if (rolesStr != null && !rolesStr.isEmpty()) {
            authorities = Arrays.stream(rolesStr.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
        }
        
        if (authorities.isEmpty()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }

        String principalName = user.getEmail();
        String password = user.getPassword() != null ? user.getPassword() : "";

        return org.springframework.security.core.userdetails.User
                .withUsername(principalName)
                .password(password)
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}



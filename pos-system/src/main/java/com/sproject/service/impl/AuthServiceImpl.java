package com.sproject.service.impl;

import com.sproject.configuration.JwtProvider;
import com.sproject.domain.UserRole;
import com.sproject.exceptions.UserException;
import com.sproject.mapper.UserMapper;
import com.sproject.modal.User;
import com.sproject.payload.dto.UserDto;
import com.sproject.payload.response.AuthResponse;
import com.sproject.repository.UserRepository;
import com.sproject.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final CustomUserImplementation customUserImplementation;

    @Override
    public AuthResponse signUp(UserDto userDto) throws UserException {
        // Check if user already exists
        User user = userRepository.findByEmail(userDto.getEmail());
        if (user != null) {
            throw new UserException("Email id already registered !");
        }

        // Check if role is admin (not allowed to sign up as admin)
        if (userDto.getRole().equals(UserRole.ROLE_ADMIN)) {
            throw new UserException("Role admin is not allowed !");
        }

        // Create new user
        User newUser = new User();
        newUser.setEmail(userDto.getEmail());
        newUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
        newUser.setRole(userDto.getRole());
        newUser.setFullName(userDto.getFullName());
        newUser.setPhone(userDto.getPhone());
        newUser.setLastLogin(LocalDateTime.now());
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setUpdatedAt(LocalDateTime.now());

        // Save user to database
        User savedUser = userRepository.save(newUser);

        // ✅ FIX: Load UserDetails with authorities
        UserDetails userDetails = customUserImplementation.loadUserByUsername(savedUser.getEmail());

        // ✅ FIX: Create Authentication with authorities
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities() // ✅ Include authorities!
        );

        // Set authentication in security context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // ✅ Generate JWT token with authorities
        String jwt = jwtProvider.generateToken(authentication);

        // Build response
        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(jwt);
        authResponse.setMessage("Registered Successfully");
        authResponse.setUser(UserMapper.toDTO(savedUser));

        return authResponse;
    }

    @Override
    public AuthResponse login(UserDto userDto) throws UserException {
        String email = userDto.getEmail();
        String password = userDto.getPassword();

        // ✅ Authenticate user (this creates authentication with authorities)
        Authentication authentication = authenticate(email, password);

        // Set authentication in security context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // ✅ Generate JWT token with authorities
        String jwt = jwtProvider.generateToken(authentication);

        // Update last login time
        User user = userRepository.findByEmail(email);
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Build response
        AuthResponse authResponse = new AuthResponse();
        authResponse.setJwt(jwt);
        authResponse.setMessage("Login Successfully");
        authResponse.setUser(UserMapper.toDTO(user));

        return authResponse;
    }

    private Authentication authenticate(String email, String password) throws UserException {
        // Load user details with authorities
        UserDetails userDetails = customUserImplementation.loadUserByUsername(email);

        if (userDetails == null) {
            throw new UserException("Email id doesn't exist !" + email);
        }

        // Verify password
        if (!passwordEncoder.matches(password, userDetails.getPassword())) {
            throw new UserException("password doesn't match");
        }

        // ✅ Return Authentication with authorities
        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities() // ✅ Include authorities!
        );
    }
}
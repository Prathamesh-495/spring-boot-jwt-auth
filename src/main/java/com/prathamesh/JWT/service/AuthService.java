package com.prathamesh.JWT.service;

import com.prathamesh.JWT.DTO.AuthResponse;
import com.prathamesh.JWT.DTO.LoginRequest;
import com.prathamesh.JWT.DTO.RegisterRequest;
import com.prathamesh.JWT.model.User;
import com.prathamesh.JWT.repositary.UserRepositary;
import com.prathamesh.JWT.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepositary userRepositary;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;


    public AuthResponse register(RegisterRequest request){
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepositary.save(user);
        String token= jwtUtil.generateToken(user.getEmail());

        return new AuthResponse(token);
    }

    public AuthResponse login(LoginRequest request){
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(),request.getPassword()));

        String token = jwtUtil.generateToken(request.getEmail());

        return new AuthResponse(token);
    }
}

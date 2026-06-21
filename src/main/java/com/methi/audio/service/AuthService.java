package com.methi.audio.service;

import com.methi.audio.dto.LoginRequest;
import com.methi.audio.dto.LoginResponse;
import com.methi.audio.dto.RegisterRequest;
import com.methi.audio.dto.AuthResponse;
import com.methi.audio.entity.User;
import com.methi.audio.enums.Role;
import com.methi.audio.exception.AppException;
import com.methi.audio.repository.UserRepository;
import com.methi.audio.security.jwt.jwtService;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final jwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    public AuthService(UserRepository userRepository, jwtService jwtService, PasswordEncoder passwordEncoder, ModelMapper modelMapper) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.modelMapper = modelMapper;
    }

    public AuthResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getUsernameOrEmail())
                .or(()->userRepository.findByUsername(loginRequest.getUsernameOrEmail()))
                .orElseThrow(()-> new AppException("User not found with email or username: " + loginRequest.getUsernameOrEmail(), HttpStatus.NOT_FOUND));

        if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())){
            throw new AppException("Incorrect Password", HttpStatus.UNAUTHORIZED);
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());

        AuthResponse authResponse = modelMapper.map(user, AuthResponse.class);
        authResponse.setToken(token);
        return authResponse;
    }

    public AuthResponse register(RegisterRequest registerRequest) {
        if(userRepository.findByUsername(registerRequest.getUsername()).isPresent()){
            throw new AppException("Username already exists",HttpStatus.BAD_REQUEST);
        }

        if(userRepository.findByEmail(registerRequest.getEmail()).isPresent()){
            throw new AppException("User with " + registerRequest.getEmail() + " already exists", HttpStatus.BAD_REQUEST);
        }

        User user = modelMapper.map(registerRequest, User.class);
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole(Role.USER);

        User save = userRepository.save(user);
        String token = jwtService.generateToken(save.getUsername(), save.getRole().name());


        AuthResponse registerResponse = modelMapper.map(save, AuthResponse.class);
        registerResponse.setToken(token);
        return registerResponse;
    }
}

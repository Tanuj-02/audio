package com.methi.audio.service;

import com.methi.audio.dto.*;
import com.methi.audio.entity.User;
import com.methi.audio.enums.AuthProvider;
import com.methi.audio.enums.Role;
import com.methi.audio.exception.AppException;
import com.methi.audio.repository.UserRepository;
import com.methi.audio.security.jwt.jwtService;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final jwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;
    private final EmailService emailService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, jwtService jwtService, PasswordEncoder passwordEncoder, ModelMapper modelMapper, EmailService emailService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.modelMapper = modelMapper;
        this.emailService = emailService;
        this.authenticationManager = authenticationManager;
    }

    private String generateOtp() {
        return String.valueOf(
                100000 + new Random().nextInt(900000)
        );
    }

    public AuthResponse login(LoginRequest loginRequest) {

        try {

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()
                    )
            );

        } catch (DisabledException e) {

            throw new AppException(
                    "Please verify your email first",
                    HttpStatus.FORBIDDEN
            );

        } catch (BadCredentialsException e) {

            throw new AppException(
                    "Invalid username/email or password",
                    HttpStatus.UNAUTHORIZED
            );
        }

        User user = userRepository
                .findByEmail(loginRequest.getUsernameOrEmail())
                .or(() -> userRepository.findByUsername(loginRequest.getUsernameOrEmail()))
                .orElseThrow(() -> new AppException(
                        "User not found",
                        HttpStatus.NOT_FOUND
                ));

        String token = jwtService.generateToken(
                user.getUsername(),
                user.getRole().name()
        );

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
        user.setAuthProvider(AuthProvider.LOCAL);

        user.setEmailVerified(false);
        String otp = generateOtp();
        user.setOtp(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));

        User save = userRepository.save(user);
        emailService.sendOtp(user.getEmail(),otp);
        String token = jwtService.generateToken(save.getUsername(), save.getRole().name());


        AuthResponse registerResponse = modelMapper.map(save, AuthResponse.class);
        registerResponse.setToken(token);
        return registerResponse;
    }

    public void verifyEmail(VerifyEmailRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(
                        () -> new AppException("User not found", HttpStatus.NOT_FOUND)
                );

        if (!user.getOtp().equals(request.getOtp())) {
            throw new AppException("Invalid OTP", HttpStatus.BAD_REQUEST);
        }

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new AppException("OTP expired", HttpStatus.BAD_REQUEST);
        }

        user.setEmailVerified(true);

        user.setOtp(null);
        user.setOtpExpiry(null);

        userRepository.save(user);
    }

    public void forgotPassword(ForgotPasswordRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(
                        () -> new AppException("User not found", HttpStatus.NOT_FOUND)
                );

        String otp = generateOtp();

        user.setOtp(otp);

        user.setOtpExpiry(
                LocalDateTime.now().plusMinutes(10)
        );

        userRepository.save(user);

        emailService.sendOtp(
                user.getEmail(),
                otp
        );
    }

    public void resetPassword(ResetPasswordRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(
                        () -> new AppException("User not found", HttpStatus.NOT_FOUND)
                );

        if (!user.getOtp().equals(request.getOtp())) {
            throw new AppException("Invalid OTP", HttpStatus.BAD_REQUEST);
        }

        if (user.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new AppException("OTP expired", HttpStatus.BAD_REQUEST);
        }

        user.setPassword(
                passwordEncoder.encode(request.getNewPassword())
        );

        user.setOtp(null);
        user.setOtpExpiry(null);

        userRepository.save(user);
    }

    public void resendOtp(ForgotPasswordRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new AppException(
                                "User not found",
                                HttpStatus.NOT_FOUND));

        if (user.isEmailVerified()) {
            throw new AppException(
                    "Email already verified",
                    HttpStatus.BAD_REQUEST);
        }

        String otp = generateOtp();

        user.setOtp(otp);

        user.setOtpExpiry(
                LocalDateTime.now().plusMinutes(10)
        );

        userRepository.save(user);

        emailService.sendOtp(
                user.getEmail(),
                otp
        );
    }
}

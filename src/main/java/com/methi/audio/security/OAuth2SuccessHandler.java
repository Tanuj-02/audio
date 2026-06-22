package com.methi.audio.security;

import com.methi.audio.entity.User;
import com.methi.audio.enums.AuthProvider;
import com.methi.audio.enums.Role;
import com.methi.audio.repository.UserRepository;
import com.methi.audio.security.jwt.jwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Random;
import java.util.UUID;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    private final jwtService jwtService;
    private final UserRepository userRepository;

    public OAuth2SuccessHandler(jwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        OAuth2User oAuth2User =
                (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {

                    User newUser = new User();

                    newUser.setName(name);
                    newUser.setEmail(email);
                    String baseUsername = name
                            .toLowerCase()
                            .replaceAll("[^a-z0-9]", "");

                    String username = baseUsername + "_"
                            + (1000 + new Random().nextInt(9000));

                    newUser.setUsername(username);
                    newUser.setPassword(
                            UUID.randomUUID().toString()
                    );

                    newUser.setRole(Role.USER);
                    newUser.setEmailVerified(true);
                    newUser.setAuthProvider(AuthProvider.GOOGLE);

                    return userRepository.save(newUser);
                });

        String token = jwtService.generateToken(
                user.getUsername(),
                user.getRole().name()
        );

        response.setContentType("application/json");

        response.getWriter().write("""
    {
        "token":"%s",
        "username":"%s",
        "email":"%s"
    }
    """.formatted(
                token,
                user.getUsername(),
                user.getEmail()
        ));

//        response.sendRedirect(
//                "http://localhost:3000/login-success?token=" + token
//        );
    }
}

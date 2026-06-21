package com.methi.audio.security;

import com.methi.audio.entity.User;
import com.methi.audio.exception.AppException;
import com.methi.audio.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class CustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String input) throws UsernameNotFoundException {
        User user = userRepository.findByEmailOrUsername(input, input)
                .orElseThrow(()->new AppException("User not Found", HttpStatus.NOT_FOUND));
        return new CustomUserDetails(user);
    }
}

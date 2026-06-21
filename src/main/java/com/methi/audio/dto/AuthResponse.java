package com.methi.audio.dto;

import com.methi.audio.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private int id;
    private String name;
    private String username;
    private String email;
    private Role role;
    private String token;
}

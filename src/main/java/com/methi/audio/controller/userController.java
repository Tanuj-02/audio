package com.methi.audio.controller;

import com.methi.audio.entity.User;
import com.methi.audio.service.userService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/user")
public class userController {
    private final userService userService;

    public userController(userService userService) {
        this.userService = userService;
    }


}

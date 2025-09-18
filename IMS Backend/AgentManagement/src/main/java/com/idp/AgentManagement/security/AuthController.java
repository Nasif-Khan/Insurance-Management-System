package com.idp.AgentManagement.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/agents/auth")
public class AuthController {

    @Autowired
    CustomUserDetailsService userDetailsService;

    @PostMapping("/login/{contactInfo}/{password}")
    public Map<String,String> login(@PathVariable String contactInfo , @PathVariable String password){


        UserDetails userDetails = userDetailsService.loadUserByUsername(contactInfo);

        if(!userDetails.getPassword().equals("{noop}" + password)){
            throw  new RuntimeException("invalid credentials");
        }

        String token = JwtUtil.generateToken(contactInfo);
        return Map.of("jwt",token);
    }
}


package com.database.demo;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;




@Controller
@RestController
public class AuthenticationController {

    
    @Autowired
    private PasswordEncoder encoder;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/api/login")
    public ResponseEntity<AuthenResponse> login( @RequestBody LoginRequest loginRequest) {
        
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String jwt = jwtUtil.generateToken(userDetails.getUsername());

            return new ResponseEntity<AuthenResponse>(new AuthenResponse(loginRequest.getUsername(), jwt), HttpStatus.ACCEPTED);
        
    }
    @PostMapping("/api/register")
    public ResponseEntity<AuthenResponse> registerAPI(@RequestBody RegisterRequest registerRequest) {
        UserEntity user = new UserEntity();
        user.username=registerRequest.getUsername();
        user.password=encoder.encode(registerRequest.getPassword());
        user.role="USER";
        String token = jwtUtil.generateToken(user.username);
        userRepository.save(user);
        return new ResponseEntity<AuthenResponse>(
                new AuthenResponse(registerRequest.getUsername(),token),HttpStatus.CREATED);
    }
    

}

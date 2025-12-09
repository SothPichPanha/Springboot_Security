package com.database.demo;

import org.springframework.context.annotation.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
 

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

private final CustomUserDetailsService customerUserDetailsService;
private final JwtFilter jwtFilter; 
public SecurityConfig(CustomUserDetailsService customerUserDetailsService, JwtFilter jwtFilter) {
    this.customerUserDetailsService = customerUserDetailsService;
    this.jwtFilter = jwtFilter;
}

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(customerUserDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

@Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {

        httpSecurity.csrf(csrf -> csrf.disable())
                    .cors(cors -> cors.disable())
                    .authenticationProvider(authProvider())
                    .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/login", "/login", "/register", "/api/register").permitAll()
                        .requestMatchers("/products").authenticated()
                        .anyRequest().authenticated()
                    )
                    .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                    .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/post/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/loginError")
                        .permitAll()
                    );

        return httpSecurity.build();

    }
    @Bean
    public org.springframework.security.authentication.AuthenticationManager authenticationManager(
            org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration config) 
            throws Exception {
        return config.getAuthenticationManager();
    }
}
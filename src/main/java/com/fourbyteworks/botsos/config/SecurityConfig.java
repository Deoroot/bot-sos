package com.fourbyteworks.botsos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import com.fourbyteworks.botsos.api.HmacAuthFilter;

@Configuration
public class SecurityConfig {
  private final HmacAuthFilter hmac;
  public SecurityConfig(HmacAuthFilter hmac) { this.hmac = hmac; }

  @Bean
  SecurityFilterChain chain(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable());
    http.headers(h -> h.frameOptions(f -> f.sameOrigin())); // H2

    http.authorizeHttpRequests(auth -> auth
        .requestMatchers("/h2/**","/actuator/health").permitAll()
        .requestMatchers("/webhook/whatsapp").permitAll()   // ← EXCEPCIÓN Necesaria (GET y POST)
        .requestMatchers("/api/**","/webhook/**").hasRole("API")
        .anyRequest().permitAll()
    );

    http.addFilterBefore(hmac, BasicAuthenticationFilter.class);
    return http.build();
  }
}

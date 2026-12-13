package com.bz.recipe.core.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@Profile("local-dev")
public class LocalDevSecurityConfig {

    static final String LOCAL_DEV_USER = "00000000-0000-0000-0000-000000000001";

    @Bean
    SecurityFilterChain localDevFilterChain(
        HttpSecurity http
    ) {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
            .anonymous(anonymous -> anonymous.principal(LOCAL_DEV_USER).authorities("ROLE_ADMIN"))
            .build();
    }
}

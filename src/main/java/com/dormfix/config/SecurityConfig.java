package com.dormfix.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/", "/error", "/webjars/**").permitAll()
            .requestMatchers("/admin/**").hasRole("ADMINISTRATOR")
            .requestMatchers("/staff/**").hasRole("MAINTENANCE_STAFF")
            .requestMatchers("/student/**").hasRole("STUDENT")
            .anyRequest().authenticated())
            .formLogin(form -> form.permitAll()).logout(logout -> logout.permitAll()).build();
    }
    // Foundation only: no default account or hard-coded password. Replace with JPA user lookup.
    @Bean
    UserDetailsService users() {
        return username -> { throw new UsernameNotFoundException("Account not provisioned"); };
    }
}

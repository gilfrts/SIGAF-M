package br.com.sigafm.config;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(a -> a.requestMatchers("/login", "/css/**", "/js/**", "/h2-console/**").permitAll().requestMatchers("/admin/**").hasRole("ADMIN").anyRequest().authenticated()).formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll()).logout(l -> l.logoutSuccessUrl("/login?logout")).csrf(c -> c.ignoringRequestMatchers("/h2-console/**")).headers(h -> h.frameOptions(f -> f.sameOrigin())).build();
    }
}

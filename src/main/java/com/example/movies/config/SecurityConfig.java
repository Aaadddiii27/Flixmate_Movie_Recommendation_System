package com.example.movies.config;

import com.example.movies.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // plug in your CorsConfigurationSource bean
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // enable CORS support (uses your CorsConfig bean)
                .cors(Customizer.withDefaults())

                // probably want to disable CSRF if you're using XHR/fetch for login
                .csrf(csrf -> csrf.disable())

                // public pages
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/login.html",
                                "/register.html",
                                "/api/users/register",
                                "/css/**",
                                "/js/**"
                        ).permitAll()
                        // everything else—including movies.html and /movies API—requires authentication
                        .anyRequest().authenticated()
                )

                // form‑login config
                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/movies.html", true)
                        .failureUrl("/login.html?error")
                        .permitAll()
                )

                // logout config
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login.html?logout")
                        .permitAll()
                );

        return http.build();
    }

    // UserDetailsService + PasswordEncoder as before…
    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return login -> userRepository.findByUsername(login)
                // optionally allow login by email as well
                .or(() -> userRepository.findByEmail(login))
                .map(user -> org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                        .password(user.getPassword())        // already encoded
                        .roles(user.getRoles().split(","))   // assumes roles stored as comma‑separated
                        .build()
                )
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + login));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

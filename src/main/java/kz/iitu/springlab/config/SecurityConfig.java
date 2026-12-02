package kz.iitu.springlab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(CustomAccessDeniedHandler accessDeniedHandler) {
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // public pages (403 page is allowed too)
                        .requestMatchers("/", "/index.html", "/login", "/error/**", "/403",
                                "/css/**", "/js/**", "/favicon.ico").permitAll()

                        // Lab 13 Task 4: load-test endpoint.
                        // TODO: remove this permission before merging lab13!
                        .requestMatchers(HttpMethod.GET, "/api/slow").permitAll()

                        // Lab 13: REST API for books
                        .requestMatchers(HttpMethod.GET, "/api/books/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/books/**").hasRole("ADMIN")

                        // Lab 13 Task 2: loans (the @Async endpoint)
                        .requestMatchers("/api/loans/**").hasRole("ADMIN")

                        // Lab 13: actuator
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/actuator/caches/**").hasRole("ADMIN")

                        // pages from earlier labs
                        .requestMatchers(HttpMethod.GET, "/books/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/books/**").hasRole("ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().denyAll()
                )
                // REST API is called with curl, so CSRF is not used for /api/**
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .formLogin(form -> form.permitAll())
                // login + password in the request (for curl)
                .httpBasic(Customizer.withDefaults())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
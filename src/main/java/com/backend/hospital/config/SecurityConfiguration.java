package com.backend.hospital.config;

import com.backend.hospital.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/**",
                                "/api/public/**",
                                "/h2-console/**",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/webjars/**"
                        ).permitAll()


                        .requestMatchers(
                                "/api/doctors",
                                "/api/doctors/specialties",
                                "/api/doctors/search",
                                "/api/doctors/specialty/**",
                                "/api/doctors/{id}"
                        ).hasAnyRole("PATIENT", "DOCTOR", "ADMIN", "STAFF", "NURSE")

                        .requestMatchers(
                                "/api/doctors/profile",
                                "/api/doctors/profile/**"
                        ).hasRole("DOCTOR")


                        .requestMatchers(
                                "/api/patients/profile",
                                "/api/patients/profile/**"
                        ).hasRole("PATIENT")

                        .requestMatchers(
                                "/api/patients",
                                "/api/patients/{id}",
                                "/api/patients/search"
                        ).hasAnyRole("ADMIN", "DOCTOR")

                        .requestMatchers(
                                "/api/appointments/my-appointments",
                                "/api/appointments/available-slots",
                                "/api/appointments",
                                "/api/appointments/{id}/cancel"
                        ).hasRole("PATIENT")

                        .requestMatchers(
                                "/api/appointments/doctor-appointments",
                                "/api/appointments/today",
                                "/api/appointments/{id}/status"
                        ).hasRole("DOCTOR")

                        .requestMatchers(
                                "/api/appointments/{id}",
                                "/api/appointments"
                        ).hasAnyRole("ADMIN", "DOCTOR", "STAFF")

                        .requestMatchers(
                                "/api/medical-records/my-records"
                        ).hasRole("PATIENT")

                        .requestMatchers(
                                "/api/medical-records",
                                "/api/medical-records/{id}",
                                "/api/medical-records/doctor-records",
                                "/api/medical-records/{id}/prescriptions"
                        ).hasAnyRole("DOCTOR", "ADMIN")

                        .requestMatchers(
                                "/api/medical-records/{id}",
                                "/api/medical-records/patient/{patientId}"
                        ).hasAnyRole("DOCTOR", "ADMIN")

                        .requestMatchers(
                                "/api/medicines",
                                "/api/medicines/{id}",
                                "/api/medicines/search",
                                "/api/medicines/category/{category}",
                                "/api/medicines/low-stock",
                                "/api/medicines/out-of-stock"
                        ).hasAnyRole("PATIENT", "DOCTOR", "ADMIN", "NURSE", "STAFF")

                        .requestMatchers(
                                "/api/medicines",
                                "/api/medicines/{id}",
                                "/api/medicines/{id}/stock",
                                "/api/medicines/{id}"
                        ).hasAnyRole("ADMIN", "NURSE")

                        .requestMatchers(
                                "/api/invoices/my-invoices"
                        ).hasRole("PATIENT")

                        .requestMatchers(
                                "/api/invoices",
                                "/api/invoices/{id}",
                                "/api/invoices/number/{invoiceNumber}",
                                "/api/invoices/status/{status}",
                                "/api/invoices/{id}/status",
                                "/api/invoices/{id}",
                                "/api/invoices/revenue"
                        ).hasAnyRole("STAFF", "ADMIN")

                        .requestMatchers(
                                "/api/inventory/**"
                        ).hasAnyRole("STAFF", "ADMIN", "NURSE")


                        .requestMatchers(
                                "/api/admin/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/api/users/profile",
                                "/api/users/profile/**"
                        ).authenticated()

                        .requestMatchers(
                                "/api/users",
                                "/api/users/{id}",
                                "/api/users/**"
                        ).hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:8100"
        ));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "X-Requested-With",
                "Accept",
                "Origin",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers"
        ));
        configuration.setExposedHeaders(Arrays.asList(
                "Access-Control-Allow-Origin",
                "Access-Control-Allow-Credentials"
        ));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
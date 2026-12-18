
package com.eventpro.config;

import com.eventpro.security.RestAccessDeniedHandler;
import com.eventpro.security.RestAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
     RestAuthenticationEntryPoint authenticationEntryPoint,
     RestAccessDeniedHandler accessDeniedHandler)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .httpBasic(basic -> basic
                        .realmName("EventPro")
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/me")
                        .authenticated()

                        .requestMatchers("/api/auth/**")
                        .permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/evenements/**"
                        ).permitAll()

                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/evenements"
                        ).hasAnyRole("ORGANISATEUR", "ADMIN")

                        .requestMatchers(HttpMethod.GET,"/api/reservations")
                        .hasAnyRole("CLIENT", "ADMIN","ORGANISATEUR")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/reservations"
                        ).hasRole("CLIENT")


                        .anyRequest()
                        .authenticated()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder) {

        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("Admin@123"))
                .roles("ADMIN")
                .build();

        UserDetails organisateur = User.builder()
                .username("organisateur")
                .password(passwordEncoder.encode("Orga@123"))
                .roles("ORGANISATEUR")
                .build();


        UserDetails client = User.builder()
                .username("client")
                .password(passwordEncoder.encode("Client@123"))
                .roles("CLIENT")
                .build();

        return new InMemoryUserDetailsManager(
                admin,
                organisateur,
                client
        );
    }
}

package com.epam.rd.autocode.spring.project.conf;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                        .requestMatchers("/error", "/error/**").permitAll()
                        .requestMatchers("/", "/books", "/books/details/**", "/h2-console/**").permitAll()
                        .requestMatchers("/registration", "/employees/registration", "/clients/registration").permitAll()

                        .requestMatchers("/clients/profile/**", "/clients/delete").hasRole("CLIENT")
                        .requestMatchers("/cart/**", "/orders/submit").hasRole("CLIENT")

                        .requestMatchers("/employees/profile/**").hasRole("EMPLOYEE")
                        .requestMatchers("/books/add", "/books/edit/**", "/books/delete/**").hasRole("EMPLOYEE")
                        .requestMatchers("/orders/confirm/**", "/clients").hasRole("EMPLOYEE")

                        .anyRequest().permitAll()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                )
                .build();
    }
}
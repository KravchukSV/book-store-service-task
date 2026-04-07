package com.epam.rd.autocode.spring.project.conf;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableWebSecurity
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

                        .requestMatchers("/clients/profile/**").hasRole("CLIENT")
                        .requestMatchers("/cart/**", "/orders/submit").hasRole("CLIENT")

                        .requestMatchers("/employees/profile/**").hasRole("EMPLOYEE")
                        .requestMatchers("/books/add", "/books/edit/**", "/books/delete/**").hasRole("EMPLOYEE")
                        .requestMatchers("/orders/confirm/**", "/clients", "/clients/**").hasRole("EMPLOYEE")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .usernameParameter("email")
                        .defaultSuccessUrl("/", false)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                )
                .build();
    }
}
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
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                        .requestMatchers("/error", "/error/**").permitAll()
                        .requestMatchers("/").permitAll()
                        .requestMatchers("/books", "/books/details/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()

                        .requestMatchers("/profile/**", "/profile/edit/**").authenticated()

                        .requestMatchers("/books/add", "/books/edit/**", "/books/delete/**").hasRole("EMPLOYEE")
                        .requestMatchers("/orders/confirm/**").hasRole("EMPLOYEE")
                        .requestMatchers("/clients", "/clients/**").hasRole("EMPLOYEE") // Список клієнтів та блок/розблок

                        .requestMatchers("/cart/**").hasRole("CLIENT")
                        .requestMatchers("/orders/submit").hasRole("CLIENT")
                        .requestMatchers("/profile/delete-account").hasRole("CLIENT")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .usernameParameter("email")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                )
                .build();
    }
}
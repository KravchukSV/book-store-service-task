package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.model.enums.State;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var employee = employeeRepository.findByEmail(email);
        if (employee.isPresent()) {
            return User.builder()
                    .username(employee.get().getEmail())
                    .password(employee.get().getPassword())
                    .roles("EMPLOYEE")
                    .build();
        }

        var client = clientRepository.findByEmail(email);
        if (client.isPresent()) {
            var cl = client.get();
            return User.builder()
                    .username(client.get().getEmail())
                    .password(client.get().getPassword())
                    .roles("CLIENT")
                    .disabled(cl.getState() == State.BLOCKED)
                    .build();
        }

        throw new UsernameNotFoundException("User with email " + email + " not found");
    }
}

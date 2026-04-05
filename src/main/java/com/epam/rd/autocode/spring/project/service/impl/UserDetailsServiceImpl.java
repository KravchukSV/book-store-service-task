package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;

    public UserDetailsServiceImpl(EmployeeRepository employeeRepository, ClientRepository clientRepository) {
        this.employeeRepository = employeeRepository;
        this.clientRepository = clientRepository;
    }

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
            return User.builder()
                    .username(client.get().getEmail())
                    .password(client.get().getPassword())
                    .roles("CLIENT")
                    .build();
        }

        throw new UsernameNotFoundException("User with email " + email + " not found");
    }
}

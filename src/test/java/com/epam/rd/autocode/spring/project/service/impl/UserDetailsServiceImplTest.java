package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.enums.State;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    private final String email = "test@test.com";

    @Test
    void loadUserByUsernameEmployee() {
        Employee employee = new Employee();
        employee.setEmail(email);
        employee.setPassword("pass");
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(employee));

        UserDetails result = userDetailsService.loadUserByUsername(email);

        assertThat(result.getUsername()).isEqualTo(email);
        assertThat(result.getAuthorities().toString()).contains("ROLE_EMPLOYEE");
    }

    @Test
    void loadUserByUsernameClient() {
        Client client = new Client();
        client.setEmail(email);
        client.setPassword("pass");

        when(employeeRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(client));

        UserDetails result = userDetailsService.loadUserByUsername(email);

        assertThat(result.getUsername()).isEqualTo(email);
        assertThat(result.getAuthorities().toString()).contains("ROLE_CLIENT");
    }

    @Test
    void loadUserByUsername_ShouldSetDisabledTrue_WhenClientIsBlocked() {
        String email = "blocked@test.com";
        Client blockedClient = new Client();
        blockedClient.setPassword("pass");
        blockedClient.setEmail(email);
        blockedClient.setState(State.BLOCKED);

        when(employeeRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(clientRepository.findByEmail(email)).thenReturn(Optional.of(blockedClient));

        UserDetails userDetails = userDetailsService.loadUserByUsername(email);

        assertThat(userDetails.isEnabled()).isFalse();
    }

    @Test
    void loadUserByUsernameNotFoundException() {
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(clientRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername(email))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining(email);
    }
}
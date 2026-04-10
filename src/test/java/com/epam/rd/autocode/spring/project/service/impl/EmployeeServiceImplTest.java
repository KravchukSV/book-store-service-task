package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private final String email = "employee@test.com";
    private Employee employee;
    private EmployeeDTO employeeDTO;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);
        employee.setEmail(email);
        employee.setPassword("encoded_pass");

        employeeDTO = new EmployeeDTO();
        employeeDTO.setEmail(email);
        employeeDTO.setPassword("raw_pass");
    }

    //test getAllEmployees
    @Test
    void getAllEmployees() {
        Page<Employee> page = new PageImpl<>(List.of(employee));
        when(employeeRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(any(Employee.class), eq(EmployeeDTO.class))).thenReturn(employeeDTO);

        List<EmployeeDTO> result = employeeService.getAllEmployees(PageRequest.of(0, 10));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPassword()).isNull();

    }

    //test getEmployeeByEmail
    @Test
    void getEmployeeByEmailSuccess() {
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(employee));
        when(modelMapper.map(any(), eq(EmployeeDTO.class))).thenReturn(employeeDTO);

        EmployeeDTO result = employeeService.getEmployeeByEmail(email);

        assertThat(result).isEqualTo(employeeDTO);
        assertThat(result.getPassword()).isNull();
        verify(employeeRepository).findByEmail(email);
    }

    @Test
    void getEmployeeByEmailNotFound() {
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> employeeService.getEmployeeByEmail(email))
                .isInstanceOf(NotFoundException.class);
        verify(employeeRepository).findByEmail(anyString());
    }


    //test updateEmployeeByEmail
    @Test
    void updateEmployeeByEmailUpdatePasswordSuccess() {
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(employee));
        when(modelMapper.map(any(), eq(Employee.class))).thenReturn(employee);
        when(passwordEncoder.encode(anyString())).thenReturn("new_encoded_pass");
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(modelMapper.map(any(), eq(EmployeeDTO.class))).thenReturn(employeeDTO);

        EmployeeDTO result = employeeService.updateEmployeeByEmail(email, employeeDTO);

        verify(passwordEncoder).encode("raw_pass");
        verify(employeeRepository).save(any());
        assertThat(result.getPassword()).isNull();
    }

    @Test
    void updateEmployeeByEmailPasswordNullSuccess() {
        employeeDTO.setPassword(null);

        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(employee));
        when(modelMapper.map(any(), eq(Employee.class))).thenReturn(employee);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(modelMapper.map(any(), eq(EmployeeDTO.class))).thenReturn(employeeDTO);

        EmployeeDTO result = employeeService.updateEmployeeByEmail(email, employeeDTO);

        verify(employeeRepository).save(any());
        assertThat(result.getPassword()).isNull();
    }

    @Test
    void updateClientByEmailAlreadyExistException() {
        String oldEmail = "old@test.com";
        String newEmail = "busy@test.com";

        EmployeeDTO updateDto = new EmployeeDTO();
        updateDto.setEmail(newEmail);

        when(employeeRepository.findByEmail(newEmail)).thenReturn(Optional.of(new Employee()));

        Assertions.assertThatThrownBy(() -> employeeService.updateEmployeeByEmail(oldEmail, updateDto))
                .isInstanceOf(AlreadyExistException.class);

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void updateClientByEmailEmailChangedAndAvailable() {
        String oldEmail = "old@test.com";
        String newEmail = "new_and_free@test.com";
        employeeDTO.setEmail(newEmail);

        when(employeeRepository.findByEmail(newEmail)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail(oldEmail)).thenReturn(Optional.of(employee));
        when(modelMapper.map(any(), eq(Employee.class))).thenReturn(employee);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(modelMapper.map(any(), eq(EmployeeDTO.class))).thenReturn(employeeDTO);

        EmployeeDTO result = employeeService.updateEmployeeByEmail(oldEmail, employeeDTO);

        assertThat(result).isNotNull();
        verify(employeeRepository).findByEmail(newEmail);
        verify(employeeRepository).save(any());
    }

    @Test
    void updateClientNotFound() {
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> employeeService.updateEmployeeByEmail(email, employeeDTO))
                .isInstanceOf(NotFoundException.class);

        verify(employeeRepository, never()).save(any());
    }

    //test deleteEmployeeByEmail
    @Test
    void deleteEmployeeByEmailSuccess() {
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployeeByEmail(email);

        verify(employeeRepository).delete(employee);
        verify(employeeRepository, times(1)).delete(any());
    }

    @Test
    void deleteEmployeeByEmailNotFound() {
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> employeeService.deleteEmployeeByEmail(email))
                .isInstanceOf(NotFoundException.class);

        verify(employeeRepository, never()).delete(any());
    }

    //test addEmployee
    @Test
    void addEmployeeSuccess() {
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(modelMapper.map(any(), eq(Employee.class))).thenReturn(employee);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded_pass");
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(modelMapper.map(any(), eq(EmployeeDTO.class))).thenReturn(employeeDTO);

        EmployeeDTO result = employeeService.addEmployee(employeeDTO);

        assertThat(result).isNotNull();
        assertThat(result.getPassword()).isNull();
        verify(passwordEncoder).encode(anyString());
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void addEmployeeAlreadyExistException() {
        when(employeeRepository.findByEmail(email)).thenReturn(Optional.of(employee));

        Assertions.assertThatThrownBy(() -> employeeService.addEmployee(employeeDTO))
                .isInstanceOf(AlreadyExistException.class);

        verify(passwordEncoder, never()).encode(anyString());
        verify(employeeRepository, never()).save(any());
    }
}
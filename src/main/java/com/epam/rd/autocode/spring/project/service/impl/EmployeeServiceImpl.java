package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, ModelMapper modelMapper, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<EmployeeDTO> getAllEmployees(Pageable pageable) {
        log.debug("Fetching all employees with pageable parameters: {}", pageable);

        List<EmployeeDTO> dtoList = employeeRepository.findAll(pageable)
                .stream().map(employee -> modelMapper.map(employee, EmployeeDTO.class))
                .toList();

        dtoList.forEach(dto -> dto.setPassword(null));

        log.info("Successfully retrieved {} employees", dtoList.size());
        return dtoList;
    }

    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        log.debug("Attempting to find employee by email: {}", email);

        EmployeeDTO employeeDTO = modelMapper
                .map(employeeRepository.findByEmail(email).orElseThrow(() -> {
                    log.warn("Employee search failed: No employee found with email {}", email);
                    return new NotFoundException();
                }), EmployeeDTO.class);

        employeeDTO.setPassword(null);
        return employeeDTO;
    }

    @Override
    @Transactional
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO employee) {
        log.info("Initiating update for employee with email: {}", email);

        if (!email.equals(employee.getEmail())) {
            if (employeeRepository.findByEmail(employee.getEmail()).isPresent()) {
                log.warn("Update conflict: Employee with email {} already exists", employee.getEmail());
                throw new AlreadyExistException();
            }
        }

        return employeeRepository.findByEmail(email)
                .map(existingEmployee -> {
                    Employee updateEmployee = modelMapper.map(employee, Employee.class);

                    if (employee.getPassword() != null) {
                        log.debug("Security event: Encoding new password for employee {}", email);
                        updateEmployee.setPassword(passwordEncoder.encode(employee.getPassword()));
                    }

                    updateEmployee.setId(existingEmployee.getId());
                    Employee savedEmployee = employeeRepository.save(updateEmployee);

                    log.info("Employee with email {} was successfully updated", email);

                    EmployeeDTO dto = modelMapper.map(savedEmployee, EmployeeDTO.class);
                    dto.setPassword(null);
                    return dto;
                })
                .orElseThrow(() -> {
                    log.error("Critical error: Cannot update employee {}, record not found", email);
                    return new NotFoundException();
                });
    }

    @Override
    @Transactional
    public void deleteEmployeeByEmail(String email) {
        log.info("Request to delete employee: {}", email);

        Optional<Employee> employeeOptional = employeeRepository.findByEmail(email);
        Employee employee = employeeOptional.orElseThrow(() -> {
            log.warn("Deletion failed: Employee with email {} not found", email);
            return new NotFoundException();
        });

        employeeRepository.delete(employee);
        log.info("Employee {} has been successfully deleted from the system", email);
    }

    @Override
    @Transactional
    public EmployeeDTO addEmployee(EmployeeDTO employee) {
        log.info("Processing registration for new employee: {}", employee.getEmail());

        if (employeeRepository.findByEmail(employee.getEmail()).isPresent()) {
            log.warn("Registration rejected: Email {} is already in use", employee.getEmail());
            throw new AlreadyExistException();
        }

        Employee employeeEntity = modelMapper.map(employee, Employee.class);

        log.debug("Security event: Hashing password using BCrypt");
        employeeEntity.setPassword(passwordEncoder.encode(employee.getPassword()));

        Employee saved = employeeRepository.save(employeeEntity);
        log.info("New employee record created with ID: {}", saved.getId());

        EmployeeDTO dto = modelMapper.map(saved, EmployeeDTO.class);
        dto.setPassword(null);

        return dto;
    }
}
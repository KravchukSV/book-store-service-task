package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
    public List<EmployeeDTO> getAllEmployees() {
        List<EmployeeDTO> dtoList = employeeRepository.findAll()
                .stream().map(employee -> modelMapper.map(employee, EmployeeDTO.class))
                .toList();

        dtoList.forEach(dto -> dto.setPassword(null));

        return dtoList;
    }

    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        EmployeeDTO employeeDTO = modelMapper
                .map(employeeRepository.findByEmail(email).orElseThrow(NotFoundException::new), EmployeeDTO.class);

        employeeDTO.setPassword(null);
        return employeeDTO;
    }

    @Override
    @Transactional
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO employee) {
        if (!email.equals(employee.getEmail())) {
            if (employeeRepository.findByEmail(employee.getEmail()).isPresent()) {
                throw new AlreadyExistException();
            }
        }
        return employeeRepository.findByEmail(email)
                .map(existingEmployee -> {

                    Employee updateEmployee = modelMapper.map(employee, Employee.class);
                    if (employee.getPassword() != null) {
                        updateEmployee.setPassword(passwordEncoder.encode(employee.getPassword()));
                    }
                    updateEmployee.setId(existingEmployee.getId());

                    EmployeeDTO dto =  modelMapper.map(employeeRepository.save(updateEmployee), EmployeeDTO.class);
                    dto.setPassword(null);
                    return dto;
                })
                .orElseThrow(NotFoundException::new);
    }

    @Override
    @Transactional
    public void deleteEmployeeByEmail(String email) {
        Optional<Employee> employeeOptional = employeeRepository.findByEmail(email);
        employeeOptional.orElseThrow(NotFoundException::new);
        employeeRepository.delete(employeeOptional.get());
    }

    @Override
    @Transactional
    public EmployeeDTO addEmployee(EmployeeDTO employee) {
        if (employeeRepository.findByEmail(employee.getEmail()).isPresent()) {
            throw new AlreadyExistException();
        }

        Employee employeeEntity = (modelMapper.map(employee, Employee.class));
        employeeEntity.setPassword(passwordEncoder.encode(employee.getPassword()));

        return modelMapper.map(employeeRepository.save(employeeEntity), EmployeeDTO.class);
    }
}

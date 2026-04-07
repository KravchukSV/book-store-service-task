package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EmployeeServiceImplTest {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void addEmployee_success() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmail("emp@mail.com");
        dto.setPassword("1234");

        EmployeeDTO saved = employeeService.addEmployee(dto);

        assertNotNull(saved);
        assertEquals("emp@mail.com", saved.getEmail());
        assertNull(saved.getPassword());
    }
}
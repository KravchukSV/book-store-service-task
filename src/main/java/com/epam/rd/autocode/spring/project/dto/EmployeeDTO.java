package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmployeeDTO{
    private Long id;
    @NotBlank(message = "{validation.user.email.required}")
    @Email(message = "{validation.user.email.format}")
    private String email;

    @NotBlank(message = "{validation.user.password.required}")
    @Size(min = 6, message = "{validation.user.password.length}")
    private String password;

    @NotBlank(message = "{validation.user.name}")
    private String name;

    @NotBlank(message = "{validation.user.phone.required}")
    @Pattern(regexp = "\\+?\\d{10,15}", message = "{validation.user.phone.format}")
    private String phone;

    @NotNull(message = "{validation.user.birthdate.required}")
    @Past(message = "{validation.user.birthdate.past}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;
}

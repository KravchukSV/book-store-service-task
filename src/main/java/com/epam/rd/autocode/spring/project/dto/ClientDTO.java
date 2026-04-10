package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ClientDTO{

    private Long id;

    @NotBlank(message = "{validation.user.email.required}")
    @Email(message = "{validation.user.email.format}")
    private String email;

    @NotBlank(message = "{validation.user.password.required}")
    @Size(min = 6, message = "{validation.user.password.length}")
    private String password;

    @NotBlank(message = "{validation.user.name}")
    private String name;

    @NotNull(message = "{validation.user.balance.min}")
    @DecimalMin(value = "0.0", message = "{validation.user.balance.min}")
    private BigDecimal balance =  BigDecimal.ZERO;

    @Override
    public String toString() {
        return "ClientDTO{" +
                "email='" + email + '\'' +
                ", password='" + password + '\'' +
                ", name='" + name + '\'' +
                ", balance=" + balance +
                '}';
    }
}

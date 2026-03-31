package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OrderDTO{

    @Email
    @NotBlank
    private String clientEmail;

    @Email
    private String employeeEmail;

    @NotNull
    private LocalDateTime orderDate;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal price;

    @NotEmpty
    private List<BookItemDTO>  bookItems;
}

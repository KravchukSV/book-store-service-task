package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import jakarta.validation.Valid;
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
    private Long id;
    @Email(message ="{validation.user.email.format}")
    @NotBlank(message = "{validation.order.client_email}")
    private String clientEmail;

    @Email(message ="{validation.user.email.format}")
    private String employeeEmail;

    @NotNull(message ="{validation.order.order_date}")
    private LocalDateTime orderDate;

    @DecimalMin(value = "0.0", message ="{validation.order.price}")
    private BigDecimal price;

    @NotEmpty(message ="{validation.order.books}")
    private List<@Valid BookItemDTO>  bookItems;

    private OrderStatus status;
}

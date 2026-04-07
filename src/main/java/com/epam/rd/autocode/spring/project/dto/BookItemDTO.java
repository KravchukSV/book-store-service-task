package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BookItemDTO {
    private Long id;

    @NotBlank(message = "{validation.book.name}")
    private String bookName;

    @Min(value = 1, message = "{validation.book.quantity.min}")
    private Integer quantity;
}

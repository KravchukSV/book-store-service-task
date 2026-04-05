package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BookDTO{

    @NotBlank(message = "{validation.book.name}")
    private String name;
    private String genre;
    private AgeGroup ageGroup;

    @NotNull(message = "{validation.book.price}")
    private BigDecimal price;

    @NotNull(message = "{validation.book.publication_date}")
    private LocalDate publicationDate;

    @NotBlank(message = "{validation.book.author}")
    private String author;

    @Min(value = 1, message = "{validation.book.page.min}")
    private Integer pages;
    private String characteristics;
    private String description;

    @NotNull(message = "{validation.book.language}")
    private Language language;
}

package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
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

    @NotEmpty
    private String name;
    private String genre;
    private AgeGroup ageGroup;

    @NotNull
    private BigDecimal price;

    @NotNull
    private LocalDate publicationDate;

    @NotNull
    private String author;

    @Min(1)
    private Integer pages;
    private String characteristics;
    private String description;

    @NotNull
    private Language language;
}

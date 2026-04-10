package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BookDTO{

    private Long id;

    @NotBlank(message = "{validation.book.name}")
    private String name;
    private String genre;
    private AgeGroup ageGroup;

    @NotNull(message = "{validation.book.price}")
    @Positive
    private BigDecimal price;

    @NotNull(message = "{validation.book.publication_date}")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate publicationDate;

    @NotBlank(message = "{validation.book.author}")
    private String author;

    @Min(value = 1, message = "{validation.book.page.min}")
    private Integer pages;
    private String characteristics;
    private String description;

    @NotNull(message = "{validation.book.language}")
    private Language language;

    @Override
    public String toString() {
        return "BookDTO{" +
                "name='" + name + '\'' +
                ", genre='" + genre + '\'' +
                ", ageGroup=" + ageGroup +
                ", price=" + price +
                ", publicationDate=" + publicationDate +
                ", author='" + author + '\'' +
                ", pages=" + pages +
                ", characteristics='" + characteristics + '\'' +
                ", description='" + description + '\'' +
                ", language=" + language +
                '}';
    }
}

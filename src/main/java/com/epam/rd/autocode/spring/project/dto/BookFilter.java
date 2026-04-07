package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;

import java.time.LocalDate;
import java.util.List;

public record BookFilter(
        List<String> genres,
        String author,
        List<AgeGroup> ageGroups,
        List<Language> languages,
        Double minPrice,
        Double maxPrice,
        LocalDate yearFrom,
        LocalDate yearTo
) {}

package com.epam.rd.autocode.spring.project.specification;

import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.dto.BookFilter;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class BookSpecification {

    public static Specification<Book> filterBy(BookFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.genres() != null && !filter.genres().isEmpty()) {
                predicates.add(root.get("genre").in(filter.genres()));
            }
            if (filter.author() != null && !filter.author().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("author")), "%" + filter.author().toLowerCase() + "%"));
            }
            if (filter.ageGroups() != null && !filter.ageGroups().isEmpty()) {
                predicates.add(root.get("ageGroup").in(filter.ageGroups()));
            }
            if (filter.languages() != null && !filter.languages().isEmpty()) {
                predicates.add(root.get("language").in(filter.languages()));
            }
            if (filter.minPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.minPrice()));
            }
            if (filter.maxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.maxPrice()));
            }
            if (filter.yearFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("publicationDate"), filter.yearFrom()));
            }
            if (filter.yearTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("publicationDate"), filter.yearTo()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Book> searchByKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + keyword.toLowerCase() + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("author")), pattern)
            );
        };
    }
}

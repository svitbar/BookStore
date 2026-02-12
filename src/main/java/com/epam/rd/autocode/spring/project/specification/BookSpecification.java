package com.epam.rd.autocode.spring.project.specification;

import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BookSpecification {
    public static Specification<Book> hasGenre(String genre) {
        return (root, query, criteriaBuilder) -> {
            if (genre == null || genre.isEmpty()) {
                return null;
            }

            return criteriaBuilder.equal(root.get("genre"), genre);
        };
    }

    public static Specification<Book> hasPriceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, builder) -> {
            if (min != null && max != null) {
                return builder.between(root.get("price"), min, max);
            }

            return null;
        };
    }

    public static Specification<Book> hasPublicationYearBetween(LocalDate start, LocalDate end) {
        return (root, query, builder) -> {
            if (start != null && end != null) {
                return builder.between(root.get("publicationYear"), start, end);
            }

            return null;
        };
    }

    public static Specification<Book> hasAgeGroup(AgeGroup ageGroup) {
        return (root, query, criteriaBuilder) -> {
            if (ageGroup == null) return null;

            return criteriaBuilder.equal(root.get("ageGroup"), ageGroup);
        };
    }

    public static Specification<Book> hasLanguage(Language language) {
        return (root, query, criteriaBuilder) -> {
            if (language == null) return null;

            return criteriaBuilder.equal(root.get("language"), language);
        };
    }
}

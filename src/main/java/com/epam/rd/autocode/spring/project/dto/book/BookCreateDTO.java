package com.epam.rd.autocode.spring.project.dto.book;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookCreateDTO{
    @NotBlank(message = "{validation.notBlank}")
    private String name;
    private String genre;
    private AgeGroup ageGroup;
    @NotNull(message = "{validation.required}")
    @DecimalMin(value = "0.01", message = "Price must be positive.")
    private BigDecimal price;
    private LocalDate publicationDate;
    @NotBlank(message = "{validation.notBlank}")
    private String author;
    @Min(value = 1, message = "Pages must be at least 1.")
    private Integer pages;
    private String description;
    @NotNull(message = "{validation.required}")
    private Language language;
}

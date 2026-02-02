package com.epam.rd.autocode.spring.project.dto.book;

import lombok.*;

import java.math.BigDecimal;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BookShortInfoDTO {
    private Long id;
    private String name;
    private BigDecimal price;
    private String author;
}

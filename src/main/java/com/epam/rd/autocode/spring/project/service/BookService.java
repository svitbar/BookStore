package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.book.BookCreateDTO;
import com.epam.rd.autocode.spring.project.dto.book.BookDTO;
import com.epam.rd.autocode.spring.project.dto.book.BookShortInfoDTO;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface BookService {

    Page<BookShortInfoDTO> getAllBooks(Pageable pageable);

    BookDTO getBookById(Long id);

    BookDTO updateBookById(Long id, BookDTO book);

    void deleteBookById(Long id);

    BookDTO addBook(BookCreateDTO book);

    BookDTO getBookByName(String name);

    List<BookDTO> getAllBooksByAuthor(String author);

    Page<BookShortInfoDTO> getAllBooksSpecification(
            Pageable pageable,
            String genre,
            BigDecimal min,
            BigDecimal max,
            LocalDate start,
            LocalDate end,
            AgeGroup ageGroup,
            Language language
    );
}

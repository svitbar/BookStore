package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.book.BookCreateDTO;
import com.epam.rd.autocode.spring.project.dto.book.BookDTO;
import com.epam.rd.autocode.spring.project.dto.book.BookShortInfoDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.impl.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {
    @Mock
    private BookRepository bookRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book book;
    private BookDTO bookDTO;
    private BookShortInfoDTO bookShortInfoDTO;
    private BookCreateDTO bookCreateDTO;

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setId(1L);
        book.setName("Test Book");
        book.setAuthor("Test Author");
        book.setGenre("Fiction");
        book.setPrice(new BigDecimal("19.99"));
        book.setPages(300);
        book.setLanguage(Language.ENGLISH);
        book.setAgeGroup(AgeGroup.ADULT);
        book.setDescription("Test description");
        book.setPublicationDate(LocalDate.of(2020, 1, 1));

        bookDTO = new BookDTO();
        bookDTO.setId(1L);
        bookDTO.setName("Test Book");
        bookDTO.setAuthor("Test Author");
        bookDTO.setGenre("Fiction");
        bookDTO.setPrice(new BigDecimal("19.99"));
        bookDTO.setPages(300);
        bookDTO.setLanguage(Language.ENGLISH);
        bookDTO.setAgeGroup(AgeGroup.ADULT);
        bookDTO.setDescription("Test description");
        bookDTO.setPublicationDate(LocalDate.of(2020, 1, 1));

        bookShortInfoDTO = new BookShortInfoDTO();
        bookShortInfoDTO.setId(1L);
        bookShortInfoDTO.setName("Test Book");
        bookShortInfoDTO.setAuthor("Test Author");
        bookShortInfoDTO.setPrice(new BigDecimal("19.99"));

        bookCreateDTO = new BookCreateDTO();
        bookCreateDTO.setName("New Book");
        bookCreateDTO.setAuthor("New Author");
        bookCreateDTO.setGenre("Fiction");
        bookCreateDTO.setPrice(new BigDecimal("29.99"));
        bookCreateDTO.setPages(400);
        bookCreateDTO.setLanguage(Language.ENGLISH);
        bookCreateDTO.setAgeGroup(AgeGroup.ADULT);
    }

    @Test
    void getAllBooks_Success_ReturnsPageOfBooks() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Book> books = Arrays.asList(book);
        Page<Book> bookPage = new PageImpl<>(books, pageable, books.size());

        when(bookRepository.findAll(pageable)).thenReturn(bookPage);
        when(modelMapper.map(book, BookShortInfoDTO.class)).thenReturn(bookShortInfoDTO);

        Page<BookShortInfoDTO> result = bookService.getAllBooks(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Book", result.getContent().get(0).getName());

        verify(bookRepository, times(1)).findAll(pageable);
        verify(modelMapper, times(1)).map(book, BookShortInfoDTO.class);
    }

    @Test
    void getAllBooks_EmptyList_ReturnsEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Book> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(bookRepository.findAll(pageable)).thenReturn(emptyPage);

        Page<BookShortInfoDTO> result = bookService.getAllBooks(pageable);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());

        verify(bookRepository, times(1)).findAll(pageable);
        verify(modelMapper, never()).map(any(), eq(BookShortInfoDTO.class));
    }

    @Test
    void getBookById_BookExists_ReturnsBookDTO() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.getBookById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Book", result.getName());

        verify(bookRepository, times(1)).findById(1L);
        verify(modelMapper, times(1)).map(book, BookDTO.class);
    }

    @Test
    void getBookById_BookNotFound_ThrowsNotFoundException() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            bookService.getBookById(999L);
        });

        assertEquals("Book with id=999 not found", exception.getMessage());
        verify(bookRepository, times(1)).findById(999L);
        verify(modelMapper, never()).map(any(), eq(BookDTO.class));
    }

    @Test
    void addBook_Success_ReturnsBookDTO() {
        when(bookRepository.existsByName("New Book")).thenReturn(false);
        when(modelMapper.map(bookCreateDTO, Book.class)).thenReturn(book);
        when(bookRepository.save(book)).thenReturn(book);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.addBook(bookCreateDTO);

        assertNotNull(result);
        assertEquals("Test Book", result.getName());

        verify(bookRepository, times(1)).existsByName("New Book");
        verify(bookRepository, times(1)).save(book);
        verify(modelMapper, times(1)).map(bookCreateDTO, Book.class);
        verify(modelMapper, times(1)).map(book, BookDTO.class);
    }

    @Test
    void addBook_BookAlreadyExists_ThrowsAlreadyExistException() {
        when(bookRepository.existsByName("New Book")).thenReturn(true);

        AlreadyExistException exception = assertThrows(AlreadyExistException.class, () -> {
            bookService.addBook(bookCreateDTO);
        });

        assertEquals("Book with name New Book already exists.", exception.getMessage());
        verify(bookRepository, times(1)).existsByName("New Book");
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBookById_Success_ReturnsUpdatedBookDTO() {
        BookDTO updatedBookDTO = new BookDTO();
        updatedBookDTO.setId(1L);
        updatedBookDTO.setName("Updated Book");
        updatedBookDTO.setAuthor("Updated Author");
        updatedBookDTO.setGenre("Science Fiction");
        updatedBookDTO.setPrice(new BigDecimal("25.99"));
        updatedBookDTO.setPages(350);
        updatedBookDTO.setLanguage(Language.UKRAINIAN);
        updatedBookDTO.setAgeGroup(AgeGroup.ADULT);
        updatedBookDTO.setDescription("Updated description");
        updatedBookDTO.setPublicationDate(LocalDate.of(2021, 1, 1));

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.findByName("Updated Book")).thenReturn(Optional.empty());
        when(bookRepository.save(book)).thenReturn(book);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(updatedBookDTO);

        BookDTO result = bookService.updateBookById(1L, updatedBookDTO);

        assertNotNull(result);
        assertEquals("Updated Book", result.getName());

        verify(bookRepository, times(1)).findById(1L);
        verify(bookRepository, times(1)).findByName("Updated Book");
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void updateBookById_BookNotFound_ThrowsNotFoundException() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            bookService.updateBookById(999L, bookDTO);
        });

        assertEquals("Book with id=999 not found", exception.getMessage());
        verify(bookRepository, times(1)).findById(999L);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBookById_DuplicateName_ThrowsAlreadyExistException() {
        BookDTO updatedBookDTO = new BookDTO();
        updatedBookDTO.setName("Duplicate Book");

        Book anotherBook = new Book();
        anotherBook.setId(2L);
        anotherBook.setName("Duplicate Book");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.findByName("Duplicate Book")).thenReturn(Optional.of(anotherBook));

        AlreadyExistException exception = assertThrows(AlreadyExistException.class, () -> {
            bookService.updateBookById(1L, updatedBookDTO);
        });

        assertEquals("Book with name Duplicate Book already exists", exception.getMessage());
        verify(bookRepository, times(1)).findById(1L);
        verify(bookRepository, times(1)).findByName("Duplicate Book");
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBookById_SameName_Success() {
        BookDTO sameNameDTO = new BookDTO();
        sameNameDTO.setName("Test Book");
        sameNameDTO.setAuthor("Updated Author");
        sameNameDTO.setGenre("Fiction");
        sameNameDTO.setPrice(new BigDecimal("19.99"));
        sameNameDTO.setPages(300);
        sameNameDTO.setLanguage(Language.ENGLISH);
        sameNameDTO.setAgeGroup(AgeGroup.ADULT);
        sameNameDTO.setDescription("Test description");
        sameNameDTO.setPublicationDate(LocalDate.of(2020, 1, 1));

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.updateBookById(1L, sameNameDTO);

        assertNotNull(result);

        verify(bookRepository, times(1)).findById(1L);
        verify(bookRepository, never()).findByName(any());
        verify(bookRepository, times(1)).save(book);
    }

    @Test
    void deleteBookById_Success() {
        when(bookRepository.existsById(1L)).thenReturn(true);
        doNothing().when(bookRepository).deleteById(1L);

        bookService.deleteBookById(1L);

        verify(bookRepository, times(1)).existsById(1L);
        verify(bookRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteBookById_BookNotFound_ThrowsNotFoundException() {
        when(bookRepository.existsById(999L)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            bookService.deleteBookById(999L);
        });

        assertEquals("Book with id=999 not found", exception.getMessage());
        verify(bookRepository, times(1)).existsById(999L);
        verify(bookRepository, never()).deleteById(any());
    }

    @Test
    void getBookByName_BookExists_ReturnsBookDTO() {
        when(bookRepository.findByName("Test Book")).thenReturn(Optional.of(book));
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.getBookByName("Test Book");

        assertNotNull(result);
        assertEquals("Test Book", result.getName());

        verify(bookRepository, times(1)).findByName("Test Book");
        verify(modelMapper, times(1)).map(book, BookDTO.class);
    }

    @Test
    void getBookByName_BookNotFound_ThrowsNotFoundException() {
        when(bookRepository.findByName("Non-existent Book")).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            bookService.getBookByName("Non-existent Book");
        });

        assertEquals("Book Non-existent Book not found", exception.getMessage());
        verify(bookRepository, times(1)).findByName("Non-existent Book");
    }

    @Test
    void getAllBooksByAuthor_BooksExist_ReturnsListOfBooks() {
        List<Book> books = Arrays.asList(book);
        when(bookRepository.findByAuthor("Test Author")).thenReturn(books);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        List<BookDTO> result = bookService.getAllBooksByAuthor("Test Author");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Author", result.get(0).getAuthor());

        verify(bookRepository, times(1)).findByAuthor("Test Author");
        verify(modelMapper, times(1)).map(book, BookDTO.class);
    }

    @Test
    void getAllBooksByAuthor_NoBooksFound_ReturnsEmptyList() {
        when(bookRepository.findByAuthor("Unknown Author")).thenReturn(Collections.emptyList());

        List<BookDTO> result = bookService.getAllBooksByAuthor("Unknown Author");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(bookRepository, times(1)).findByAuthor("Unknown Author");
        verify(modelMapper, never()).map(any(), eq(BookDTO.class));
    }

    @Test
    void getAllBooksSpecification_WithFilters_ReturnsFilteredBooks() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Book> books = Arrays.asList(book);
        Page<Book> bookPage = new PageImpl<>(books, pageable, books.size());

        when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);
        when(modelMapper.map(book, BookShortInfoDTO.class)).thenReturn(bookShortInfoDTO);

        Page<BookShortInfoDTO> result = bookService.getAllBooksSpecification(
                pageable,
                "Fiction",
                new BigDecimal("10.00"),
                new BigDecimal("30.00"),
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2023, 1, 1),
                AgeGroup.ADULT,
                Language.ENGLISH
        );

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Test Book", result.getContent().get(0).getName());

        verify(bookRepository, times(1)).findAll(any(Specification.class), eq(pageable));
        verify(modelMapper, times(1)).map(book, BookShortInfoDTO.class);
    }

    @Test
    void getAllBooksSpecification_NoFilters_ReturnsAllBooks() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Book> books = Arrays.asList(book);
        Page<Book> bookPage = new PageImpl<>(books, pageable, books.size());

        when(bookRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(bookPage);
        when(modelMapper.map(book, BookShortInfoDTO.class)).thenReturn(bookShortInfoDTO);

        Page<BookShortInfoDTO> result = bookService.getAllBooksSpecification(
                pageable, null, null, null, null, null, null, null
        );

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(bookRepository, times(1)).findAll(any(Specification.class), eq(pageable));
    }
}

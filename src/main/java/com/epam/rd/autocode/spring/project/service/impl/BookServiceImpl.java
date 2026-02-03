package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.book.BookCreateDTO;
import com.epam.rd.autocode.spring.project.dto.book.BookDTO;
import com.epam.rd.autocode.spring.project.dto.book.BookShortInfoDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.specification.BookSpecification;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    public BookServiceImpl(BookRepository bookRepository, ModelMapper modelMapper) {
        this.bookRepository = bookRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public Page<BookShortInfoDTO> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable)
                .map(entity -> modelMapper.map(entity, BookShortInfoDTO.class));
    }

    @Override
    public BookDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Book with id=" + id + " not found"));
        return modelMapper.map(book, BookDTO.class);
    }

    @Override
    @Transactional
    public BookDTO updateBookById(Long id, BookDTO book) {
        Book bookEntity = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Book with id=" + id + " not found"));

        if (!bookEntity.getName().equals(book.getName())) {
            bookRepository.findByName(book.getName()).ifPresent(existingBook -> {
                throw new AlreadyExistException("Book with name " + book.getName() + " already exists");
            });
        }

        bookEntity.setName(book.getName());
        bookEntity.setGenre(book.getGenre());
        bookEntity.setAuthor(book.getAuthor());
        bookEntity.setDescription(book.getDescription());
        bookEntity.setLanguage(book.getLanguage());
        bookEntity.setPrice(book.getPrice());
        bookEntity.setPages(book.getPages());
        bookEntity.setAgeGroup(book.getAgeGroup());
        bookEntity.setPublicationDate(book.getPublicationDate());

        return modelMapper.map(bookRepository.save(bookEntity), BookDTO.class);
    }

    @Override
    @Transactional
    public void deleteBookById(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new NotFoundException("Book with id=" + id + " not found");
        }

        bookRepository.deleteById(id);
    }

    @Override
    @Transactional
    public BookDTO addBook(BookCreateDTO book) {
        if (bookRepository.existsByName(book.getName())) {
            throw new AlreadyExistException("Book with name " + book.getName() + " already exists.");
        }

        Book entity = modelMapper.map(book, Book.class);
        Book savedBook = bookRepository.save(entity);
        return modelMapper.map(savedBook, BookDTO.class);
    }

    @Override
    public BookDTO getBookByName(String name) {
        Book book = bookRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Book " + name + " not found"));
        return modelMapper.map(book, BookDTO.class);
    }

    @Override
    public List<BookDTO> getAllBooksByAuthor(String author) {
        return bookRepository.findByAuthor(author)
                .stream()
                .map(entity -> modelMapper.map(entity, BookDTO.class))
                .toList();
    }

    @Override
    public Page<BookShortInfoDTO> getAllBooksSpecification(Pageable pageable, String genre, BigDecimal min, BigDecimal max, LocalDate start, LocalDate end, AgeGroup ageGroup, Language language) {
        Specification<Book> spec = Specification.where(BookSpecification.hasGenre(genre))
                .and(BookSpecification.hasAgeGroup(ageGroup))
                .and(BookSpecification.hasLanguage(language))
                .and(BookSpecification.hasPriceBetween(min, max))
                .and(BookSpecification.hasPublicationYearBetween(start, end));

        return bookRepository.findAll(spec, pageable)
                .map(entity -> modelMapper.map(entity, BookShortInfoDTO.class));
    }
}

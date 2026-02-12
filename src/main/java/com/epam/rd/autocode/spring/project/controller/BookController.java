package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.book.BookCreateDTO;
import com.epam.rd.autocode.spring.project.dto.book.BookDTO;
import com.epam.rd.autocode.spring.project.dto.book.BookShortInfoDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.validation.Valid;
import org.springframework.cglib.core.Local;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final MessageSource messageSource;

    public BookController(BookService bookService, MessageSource messageSource) {
        this.bookService = bookService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String getAllBooks(
            Model model,
            @PageableDefault(size = 5, sort = "name") Pageable pageable
    ) {
        Page<BookShortInfoDTO> bookPage = bookService.getAllBooks(pageable);

        model.addAttribute("ageGroups", AgeGroup.values());
        model.addAttribute("languages", Language.values());

        String currentSort = pageable.getSort().stream()
                .map(order -> order.getProperty() + "," + order.getDirection().name().toLowerCase())
                .findFirst()
                .orElse("name,asc");
        model.addAttribute("currentSortField", currentSort);

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", bookPage.getNumber());
        model.addAttribute("totalPages", bookPage.getTotalPages());

        return "books";
    }

    @GetMapping("/{id}")
    public String getBookById(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        return "book-details";
    }

    @GetMapping("/new")
    public String showAddBookForm(Model model) {
        model.addAttribute("book", new BookCreateDTO());
        model.addAttribute("languages", Language.values());
        model.addAttribute("ageGroups", AgeGroup.values());

        return "book-create-form";
    }

    @PostMapping("/new")
    public String addBook(
            @Valid @ModelAttribute("book") BookCreateDTO book,
            BindingResult result,
            Model model,
            Locale locale
    ) {
        if (result.hasErrors()) {
            model.addAttribute("languages", Language.values());
            model.addAttribute("ageGroups", AgeGroup.values());
            return "book-create-form";
        }

        try {
            Long bookId = bookService.addBook(book).getId();
            return "redirect:/books/" + bookId;
        } catch (AlreadyExistException ex) {
            String msg = messageSource.getMessage("msg.error.book.already.exists", null, locale);
            result.rejectValue("name","already.exists", msg);
            model.addAttribute("languages", Language.values());
            model.addAttribute("ageGroups", AgeGroup.values());
            return "book-create-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditBookForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        model.addAttribute("languages", Language.values());
        model.addAttribute("ageGroups", AgeGroup.values());

        return "book-edit-form";
    }

    @PostMapping("/{id}/edit")
    public String updateBookById(
            @PathVariable Long id,
            @Valid @ModelAttribute("book") BookDTO book,
            BindingResult result,
            Model model,
            Locale locale
    ) {
        book.setId(id);

        if (result.hasErrors()) {
            model.addAttribute("languages", Language.values());
            model.addAttribute("ageGroups", AgeGroup.values());
            return "book-edit-form";
        }

        try {
            bookService.updateBookById(id, book);
            return "redirect:/books/" + id;
        } catch (AlreadyExistException ex) {
            String msg = messageSource.getMessage("msg.error.book.already.exists", null, locale);
            result.rejectValue("name","already.exists", msg);
            model.addAttribute("languages", Language.values());
            model.addAttribute("ageGroups", AgeGroup.values());
            return "book-edit-form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteBookById(@PathVariable Long id) {
        bookService.deleteBookById(id);
        return "redirect:/books";
    }

    // SEARCHING

//    @GetMapping("/books/search")
//    public String getBookByName(@RequestParam String name) {
//        BookDTO book = bookService.getBookByName(name);
//        return "books";
//    }

//
//    @GetMapping
//    public String getAllBooks(@RequestParam String author) {
//        List<BookDTO> books = bookService.getAllBooksByAuthor(author);
//        return "books";
//    }

//    @GetMapping("/books/search")
//    public String searchBooks(
//            @RequestParam(required = false) String genre,
//            @RequestParam(required = false) BigDecimal minPrice,
//            @RequestParam(required = false) BigDecimal maxPrice,
//            @RequestParam(required = false) LocalDate startDate,
//            @RequestParam(required = false) LocalDate endDate,
//            @RequestParam(required = false) AgeGroup ageGroup,
//            @RequestParam(required = false) Language language,
//            Model model,
//            @PageableDefault(size = 5, sort = "name") Pageable pageable
//    ) {
//        Page<BookShortInfoDTO> books = bookService.getAllBooksSpecification(
//                pageable,
//                genre,
//                minPrice,
//                maxPrice,
//                startDate,
//                endDate,
//                ageGroup,
//                language
//        );
//
//        model.addAttribute("books", books);
//        model.addAttribute("languages", Language.values());
//        model.addAttribute("ageGroups", AgeGroup.values());
//
//        model.addAttribute("selectedGenre", genre);
//        model.addAttribute("selectedLanguage", language);
//        model.addAttribute("selectedAgeGroup", ageGroup);
//        model.addAttribute("minPrice", minPrice);
//        model.addAttribute("maxPrice", maxPrice);
//
//        return "books";
//    }
}

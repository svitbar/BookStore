package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.CartDTO;
import com.epam.rd.autocode.spring.project.dto.user.UserDTO;
import com.epam.rd.autocode.spring.project.model.UserInfoDetails;
import com.epam.rd.autocode.spring.project.service.CartService;
import com.epam.rd.autocode.spring.project.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    // GET CART

    @GetMapping
    @PreAuthorize("hasRole('CLIENT')")
    public String viewCart(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            Model model
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        CartDTO cart = cartService.getCartByUserId(user.getId());

        model.addAttribute("cart", cart);
        model.addAttribute("user", user);

        return "cart";
    }

    // ADD BOOK TO CART

    @PostMapping("/add/{bookId}")
    @PreAuthorize("hasRole('CLIENT')")
    public String addBookToCart(
            @PathVariable Long bookId,
            @AuthenticationPrincipal UserInfoDetails userDetails,
            RedirectAttributes redirectAttributes
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        cartService.addBookToCart(bookId, user.getId());

        return "redirect:/books";
    }

    // UPDATE BOOK IN CART

    @PostMapping("/update/{cartItemId}")
    @PreAuthorize("hasRole('CLIENT')")
    public String addBookToCart(
            @PathVariable Long cartItemId,
            @RequestParam Integer quantity,
            @AuthenticationPrincipal UserInfoDetails userDetails
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        cartService.updateCartItemQuantity(cartItemId, user.getId(), quantity);

        return "redirect:/cart";
    }

    @PostMapping("/remove/{cartItemId}")
    @PreAuthorize("hasRole('CLIENT')")
    public String removeFromCart(
            @PathVariable Long cartItemId,
            @AuthenticationPrincipal UserInfoDetails userDetails
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        cartService.removeBookFromCart(cartItemId, user.getId());

        return "redirect:/cart";
    }

    @PostMapping("/clear")
    @PreAuthorize("hasRole('CLIENT')")
    public String clearCart(
            @AuthenticationPrincipal UserInfoDetails userDetails
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        cartService.clearCart(user.getId());

        return "redirect:/cart";
    }

    //    @GetMapping
//    public String getCart(
//            Model model,
//            @PageableDefault(size = 5, sort = "name") Pageable pageable
//    ) {
////        Page<BookShortInfoDTO> bookPage = bookService.getAllBooks(pageable);
////
////        String currentSort = pageable.getSort().stream()
////                .map(order -> order.getProperty() + "," + order.getDirection().name().toLowerCase())
////                .findFirst()
////                .orElse("name,asc");
////        model.addAttribute("currentSortField", currentSort);
////
////        model.addAttribute("books", bookPage.getContent());
////        model.addAttribute("currentPage", bookPage.getNumber());
////        model.addAttribute("totalPages", bookPage.getTotalPages());
//
//        return "cart";
//    }
}

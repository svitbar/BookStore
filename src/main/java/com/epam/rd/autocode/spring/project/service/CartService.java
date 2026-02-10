package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.CartDTO;
import com.epam.rd.autocode.spring.project.model.User;

public interface CartService {
    void createCart(User user);

    CartDTO addBookToCart(Long bookId, Long userId);

    void deleteCart(Long userId);

    CartDTO getCartByUserId(Long userId);

    CartDTO updateCartItemQuantity(Long cartItemId, Long userId, Integer quantity);

    CartDTO removeBookFromCart(Long cartItemId, Long userId);

    void clearCart(Long userId);
}

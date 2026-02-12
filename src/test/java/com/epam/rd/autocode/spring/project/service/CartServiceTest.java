package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.CartDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Cart;
import com.epam.rd.autocode.spring.project.model.CartItem;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.CartItemRepository;
import com.epam.rd.autocode.spring.project.repo.CartRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {
    @Mock
    private CartRepository cartRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private CartServiceImpl cartService;

    private User user;
    private Cart cart;
    private Book book;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");

        cart = new Cart(user);
        cart.setId(1L);

        book = new Book();
        book.setId(1L);
        book.setPrice(BigDecimal.valueOf(20.0));

        cartItem = new CartItem(cart, book);
        cartItem.setId(1L);
    }

    @Test
    void createCart_Success() {
        cartService.createCart(user);
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    void addBookToCart_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(modelMapper.map(any(Cart.class), eq(CartDTO.class))).thenReturn(new CartDTO());

        CartDTO result = cartService.addBookToCart(1L, 1L);

        assertNotNull(result);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void addBookToCart_UserNotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cartService.getCartByUserId(1L));
        verifyNoInteractions(cartRepository);
    }

    @Test
    void addBookToCart_CartNotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cartService.addBookToCart(1L, 1L));

        verify(bookRepository, never()).findById(1L);
    }

    @Test
    void addBookToCart_BookNotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cartService.addBookToCart(1L, 1L));

        verify(cartRepository).findByUser(user);
        verify(cartRepository, never()).save(any(Cart.class));
    }

    @Test
    void deleteCart_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        cartService.deleteCart(1L);
        verify(cartRepository).delete(cart);
    }

    @Test
    void getCartByUserId_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(modelMapper.map(cart, CartDTO.class)).thenReturn(new CartDTO());

        CartDTO result = cartService.getCartByUserId(1L);

        assertNotNull(result);
        verify(cartRepository).findByUser(user);
    }

    @Test
    void getCartByUserId_UserNotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cartService.getCartByUserId(1L));
        verifyNoInteractions(cartRepository);
    }

    @Test
    void getCartByUserId_CartNotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cartService.getCartByUserId(1L));
        verify(cartRepository).findByUser(user);
    }

    @Test
    void updateCartItemQuantity_Success() {
        int newQuantity = 5;
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));
        when(modelMapper.map(cart, CartDTO.class)).thenReturn(new CartDTO());

        cartService.updateCartItemQuantity(1L, 1L, newQuantity);

        assertEquals(newQuantity, cartItem.getQuantity());
        verify(cartItemRepository).save(cartItem);
    }

    @Test
    void updateCartItemQuantity_WrongUser_ThrowsException() {
        Cart differentCart = new Cart();
        differentCart.setId(99L);
        cartItem.setCart(differentCart);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));

        assertThrows(IllegalArgumentException.class,
                () -> cartService.updateCartItemQuantity(1L, 1L, 5));
    }

    @Test
    void removeBookFromCart_Success() {
        cart.getItems().add(cartItem);
        cartItem.setCart(cart);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(modelMapper.map(cart, CartDTO.class)).thenReturn(new CartDTO());

        CartDTO result = cartService.removeBookFromCart(1L, 1L);

        assertNotNull(result);
        assertFalse(cart.getItems().contains(cartItem));

        verify(cartItemRepository).delete(cartItem);
        verify(cartRepository).save(cart);
    }

    @Test
    void removeBookFromCart_WrongCart_ThrowsException() {
        Cart otherCart = new Cart();
        otherCart.setId(999L);
        cartItem.setCart(otherCart);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> cartService.removeBookFromCart(1L, 1L));

        assertEquals("Cart item does not belong to this user's cart", exception.getMessage());

        verify(cartItemRepository, never()).delete(any());
        verify(cartRepository, never()).save(any());
    }

    @Test
    void clearCart_Success() {
        cart.addItem(cartItem);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user)).thenReturn(Optional.of(cart));

        cartService.clearCart(1L);

        assertTrue(cart.getItems().isEmpty());
        verify(cartRepository).save(cart);
    }
}

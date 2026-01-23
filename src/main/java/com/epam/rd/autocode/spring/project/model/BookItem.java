package com.epam.rd.autocode.spring.project.model;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class BookItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Order order;
    @ManyToOne
    private Book book;
    private Integer quantity;

    public BookItem() {
    }

    public BookItem(Long id, Order order, Book book, Integer quantity) {
        this.id = id;
        this.order = order;
        this.book = book;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        BookItem bookItem = (BookItem) o;
        return Objects.equals(id, bookItem.id) && Objects.equals(order, bookItem.order) && Objects.equals(book, bookItem.book) && Objects.equals(quantity, bookItem.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, order, book, quantity);
    }

    @Override
    public String toString() {
        return "BookItem{" +
                "id=" + id +
                ", order=" + order +
                ", book=" + book +
                ", quantity=" + quantity +
                '}';
    }
}

package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.user.UserDTO;
import com.epam.rd.autocode.spring.project.model.UserInfoDetails;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private final UserService userService;
    private final OrderService orderService;

    public OrderController(UserService userService, OrderService orderService) {
        this.userService = userService;
        this.orderService = orderService;
    }

    @PostMapping("/new")
    @PreAuthorize("hasRole('CLIENT')")
    public String createOrder(
            @AuthenticationPrincipal UserInfoDetails userDetails
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        orderService.createOrder(user.getId());

        return "redirect:/cart";
    }

    // GET ORDER

    @GetMapping("/{id}")
    public String getBookById(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @PathVariable Long id,
            Model model
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        OrderDTO order = orderService.getOrderById(id, user.getId());

        model.addAttribute("order", order);

        return "order-details";
    }

    // EDIT ORDER - EMPLOYEE
}

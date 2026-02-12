package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.OrderSummaryDTO;
import com.epam.rd.autocode.spring.project.dto.user.UserDTO;
import com.epam.rd.autocode.spring.project.exception.NotEnoughMoneyException;
import com.epam.rd.autocode.spring.project.model.UserInfoDetails;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.UserService;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private final UserService userService;
    private final OrderService orderService;
    public final MessageSource  messageSource;

    public OrderController(UserService userService, OrderService orderService, MessageSource messageSource) {
        this.userService = userService;
        this.orderService = orderService;
        this.messageSource = messageSource;
    }

    @PostMapping("/new")
    @PreAuthorize("hasRole('CLIENT')")
    public String createOrder(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            RedirectAttributes redirectAttributes,
            Locale locale
    ) {
        try {
            UserDTO user = userService.getUserByEmail(userDetails.getUsername());
            orderService.createOrder(user.getId());
        } catch (NotEnoughMoneyException e) {
            String msg = messageSource.getMessage("msg.error.book.already.exists", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
        }

        return "redirect:/cart";
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public String getOrderById(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @PathVariable Long id,
            Model model
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        OrderDTO order = orderService.getOrderById(id, user.getId());

        model.addAttribute("order", order);

        return "order-details";
    }

    @GetMapping("/my")
    public String showOrders(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            Model model,
            @PageableDefault(size = 5, sort = "totalPrice") Pageable pageable
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        Page<OrderSummaryDTO> orderPage = orderService.getAllOrdersByClientId(user.getId(), pageable);

        String currentSort = pageable.getSort().stream()
                .map(order -> order.getProperty() + "," + order.getDirection().name().toLowerCase())
                .findFirst()
                .orElse("totalPrice,asc");
        model.addAttribute("currentSortField", currentSort);

        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", orderPage.getNumber());
        model.addAttribute("totalPages", orderPage.getTotalPages());

        model.addAttribute("user", user);
        model.addAttribute("activeTab", "orders");

        return "account";
    }

    @GetMapping("/my/{id}")
    @PreAuthorize("hasRole('CLIENT')")
    public String getClientOrderById(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @PathVariable Long id,
            Model model
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        OrderDTO order = orderService.getOrderById(id, user.getId());

        model.addAttribute("order", order);

        return "order-details";
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showEmployeeOrders(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @PageableDefault(size = 5, sort = "orderDate", direction = Sort.Direction.DESC) Pageable pageable,
            Model model
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        Page<OrderSummaryDTO> orders = orderService.getAllOrdersByEmployeeId(user.getId(), pageable);

        model.addAttribute("user", user);
        model.addAttribute("orders", orders.getContent());
        model.addAttribute("currentPage", orders.getNumber());
        model.addAttribute("totalPages", orders.getTotalPages());
        model.addAttribute("activeTab", "employee-orders");
        model.addAttribute("allStatuses", OrderStatus.values());

        return "account";
    }

    @PostMapping("/{orderId}/status")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus newStatus,
            @AuthenticationPrincipal UserInfoDetails userDetails,
            RedirectAttributes redirectAttributes,
            Locale locale
    ) {
        try {
            UserDTO employee = userService.getUserByEmail(userDetails.getUsername());
            orderService.updateOrderStatus(orderId, newStatus, employee.getId());

            redirectAttributes.addFlashAttribute("successMessage",
                    "Order #" + orderId + " status updated to " + newStatus);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            String msg = messageSource.getMessage("msg.error.order.final", null, locale);
            redirectAttributes.addFlashAttribute("errorMessage", msg);
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update order status. Please try again.");
        }

        return "redirect:/orders/assigned";
    }

    @GetMapping("/unassigned")
    @PreAuthorize("hasRole('ADMIN')")
    public String showOrderAssignments(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @PageableDefault(size = 5, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,
            Model model
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        Page<OrderSummaryDTO> unassignedOrderPage = orderService.getUnassignedOrders(pageable);
        Page<UserDTO> employees = userService.getAllEmployees(pageable);

        model.addAttribute("user", user);
        model.addAttribute("unassignedOrders", unassignedOrderPage.getContent());
        model.addAttribute("employees", employees.getContent());
        model.addAttribute("currentPage", employees.getNumber());
        model.addAttribute("totalPages", employees.getTotalPages());
        model.addAttribute("activeTab", "order-assignments");

        return "account";
    }

    @PostMapping("/{orderId}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public String assignOrder(
            @PathVariable Long orderId,
            @RequestParam Long employeeId
    ) {
        orderService.assignOrderToEmployee(orderId, employeeId);

        return "redirect:/orders/unassigned";
    }
}

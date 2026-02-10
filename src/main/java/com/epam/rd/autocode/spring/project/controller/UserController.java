package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderSummaryDTO;
import com.epam.rd.autocode.spring.project.dto.user.*;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.UserInfoDetails;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.service.ClientProfileService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.utils.CookieUtils;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class UserController {

    private final UserService userService;
    private final ClientProfileService clientProfileService;
    public final OrderService orderService;

    public UserController(UserService userService, ClientProfileService clientProfileService, OrderService orderService) {
        this.userService = userService;
        this.clientProfileService = clientProfileService;
        this.orderService = orderService;
    }

    // SIGN UP - ONLY CLIENTS

    @GetMapping("/signup")
    public String showSignUp(Model model) {
        model.addAttribute("user", new UserRegisterDTO());
        return "sign-up";
    }

    @PostMapping("/signup")
    public String signUpUser(
            @Valid @ModelAttribute("user") UserRegisterDTO user,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            return "sign-up";
        }

        try {
            UserDTO userDTO = userService.addUser(user);
            model.addAttribute("user", userDTO);

            model.addAttribute("activeTab", "profile");
            model.addAttribute("user", userDTO);

            return "redirect:/auth/login";
        } catch (AlreadyExistException ex) {
            result.rejectValue("email","error.user", ex.getMessage());

            return "sign-up";
        }
    }

    @GetMapping("/account")
    public String showProfile(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            Model model
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());

        model.addAttribute("user", user);
        model.addAttribute("activeTab", "profile");
        model.addAttribute("updatePasswordDTO", new UpdatePasswordDTO());

        return "account";
    }

    @GetMapping("/account/balance")
    @PreAuthorize("hasRole('CLIENT')")
    public String showBalance(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            Model model
    ) {
        ClientDTO clientDTO = clientProfileService.getClientByEmail(userDetails.getUsername());

        model.addAttribute("user", clientDTO.getUser());
        model.addAttribute("balance", clientDTO.getBalance());
        model.addAttribute("activeTab", "balance");

        return "account";
    }

    @PostMapping("/account/balance/add")
    @PreAuthorize("hasRole('CLIENT')")
    public String addToBalance(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @Valid @ModelAttribute BalanceDTO balanceDTO,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            ClientDTO clientDTO = clientProfileService.getClientByEmail(userDetails.getUsername());

            model.addAttribute("user", clientDTO.getUser());
            model.addAttribute("balance", clientDTO.getBalance());
            model.addAttribute("activeTab", "balance");
            model.addAttribute("errorMessage", result.getFieldError());

            return "account";
        }

        try {
            UserDTO user = userService.getUserByEmail(userDetails.getUsername());
            clientProfileService.addBalance(user.getId(), balanceDTO.getAmount());

            redirectAttributes.addFlashAttribute("successMessage", "Successfully added " + balanceDTO.getAmount() + " to your balance!");
            return "redirect:/account/balance";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to add balance. Please try again.");
            return "redirect:/account/balance";
        }
    }

    @PostMapping("/account/update")
    public String updateUsername(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @Valid @ModelAttribute UsernameUpdateDTO usernameUpdateDTO,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());

        if (result.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("activeTab", "profile");
            model.addAttribute("errorMessage", result.getFieldError());

            return "account";
        }

        try {
            userService.updateUsername(user.getId(), usernameUpdateDTO.getUsername());

            redirectAttributes.addFlashAttribute("successMessage", "Username was successfully updated.");
            return "redirect:/account";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update username. Please try again.");
            return "redirect:/account";
        }
    }

    @PostMapping("/account/password")
    public String updatePassword(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @Valid @ModelAttribute("updatePasswordDTO") UpdatePasswordDTO updatePasswordDTO,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());

        if (result.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("activeTab", "profile");

            return "account";
        }

        try {
            userService.updatePassword(user.getId(), updatePasswordDTO);

            redirectAttributes.addFlashAttribute("successMessage", "Password was successfully updated.");
            return "redirect:/account";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update password. Please try again.");
            return "redirect:/account";
        }
    }

    @GetMapping("/account/orders")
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

    // DELETE USER - ALL

    @PostMapping("/account/delete")
    public String deleteUserById(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            HttpServletResponse response,
            RedirectAttributes redirectAttributes
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        userService.deleteUser(user.getId());

        CookieUtils.deleteCookie("ACCESS_TOKEN", response);
        CookieUtils.deleteCookie("REFRESH_TOKEN", response);

        SecurityContextHolder.clearContext();

        return "redirect:/auth/login";
    }

    // EMPLOYEE

    @GetMapping("/account/employee/orders")
    @PreAuthorize("hasAnyRole('EMPLOYEE')")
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

    @PostMapping("/account/employee/orders/update-status")
    @PreAuthorize("hasAnyRole('EMPLOYEE')")
    public String updateOrderStatus(
            @RequestParam Long orderId,
            @RequestParam OrderStatus newStatus,
            @AuthenticationPrincipal UserInfoDetails userDetails
    ) {
        UserDTO employee = userService.getUserByEmail(userDetails.getUsername());
        orderService.updateOrderStatus(orderId, newStatus, employee.getId());

        return "redirect:/account/employee/orders";
    }

    @GetMapping("/account/employee/clients")
    @PreAuthorize("hasAnyRole('EMPLOYEE')")
    public String showManageClients(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @PageableDefault(size = 5, sort = "username") Pageable pageable,
            Model model
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        Page<ClientSummaryDTO> clients = clientProfileService.getAllClients(pageable);

        model.addAttribute("user", user);
        model.addAttribute("clients", clients.getContent());
        model.addAttribute("currentPage", clients.getNumber());
        model.addAttribute("totalPages", clients.getTotalPages());
        model.addAttribute("activeTab", "manage-clients");

        return "account";
    }

    @PostMapping("/account/employee/clients/toggle-status")
    @PreAuthorize("hasAnyRole('EMPLOYEE')")
    public String toggleAccountState(
            @RequestParam Long clientId,
            @AuthenticationPrincipal UserInfoDetails userDetails
    ) {
        clientProfileService.toggleBlockState(clientId);

        return "redirect:/account/employee/clients";
    }

    // ADMIN

    @GetMapping("/account/admin/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public String showManageStaff(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @PageableDefault(size = 5, sort = "username") Pageable pageable,
            Model model
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        Page<UserDTO> employees = userService.getAllEmployees(pageable);

        model.addAttribute("user", user);
        model.addAttribute("employees", employees.getContent());
        model.addAttribute("currentPage", employees.getNumber());
        model.addAttribute("totalPages", employees.getTotalPages());
        model.addAttribute("activeTab", "manage-staff");

        return "account";
    }

    @PostMapping("/account/admin/staff/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addEmployee(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password
    ) {
        EmployeeRegisterDTO employeeDTO = new EmployeeRegisterDTO();
        employeeDTO.setUsername(username);
        employeeDTO.setEmail(email);
        employeeDTO.setPassword(password);

        userService.registerEmployee(employeeDTO);
        return "redirect:/account/admin/staff";
    }

    @PostMapping("/account/admin/staff/remove")
    @PreAuthorize("hasRole('ADMIN')")
    public String removeEmployee(
            @RequestParam Long employeeId,
            RedirectAttributes redirectAttributes
    ) {
        userService.deleteUser(employeeId);

        return "redirect:/account/admin/staff";
    }

    @GetMapping("/account/admin/orders")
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
        model.addAttribute("unassignedOrders", unassignedOrderPage);
        model.addAttribute("employees", employees.getContent());
        model.addAttribute("currentPage", employees.getNumber());
        model.addAttribute("totalPages", employees.getTotalPages());
        model.addAttribute("activeTab", "order-assignments");

        return "account";
    }

    @PostMapping("/account/admin/orders/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public String assignOrder(
            @RequestParam Long orderId,
            @RequestParam Long employeeId,
            RedirectAttributes redirectAttributes
    ) {
        orderService.assignOrderToEmployee(orderId, employeeId);

        return "redirect:/account/admin/orders";
    }
}

package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderSummaryDTO;
import com.epam.rd.autocode.spring.project.dto.user.*;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.UserInfoDetails;
import com.epam.rd.autocode.spring.project.service.ClientProfileService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.utils.CookieUtils;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
        Page<OrderSummaryDTO> orderPage = orderService.getAllClientOrders(user.getId(), pageable);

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

    // ADD NEW USER, DELETE USER, GET ALL USERS - ONLY ADMIN

    @GetMapping("/admin/users/new")
    public String showAddNewUserForm(Model model) {
        model.addAttribute("user", new EmployeeDTO());

        return "add-new-employee-form";
    }

    @PostMapping("/new")
    public String addNewEmployee(
            @Valid @ModelAttribute("user") EmployeeDTO employee,
            BindingResult result,
            Model model
    ) {
//        if (result.hasErrors()) {
//            return "add-new-employee-form";
//        }
//
//        try {
//            Long id = userService.addNewEmployee(employee).getId();
//            return "redirect:/admin/users/" + id;
//        } catch (AlreadyExistException ex) {
//            result.rejectValue("email","already.exists", ex.getMessage());
//            return "add-new-employee-form";
//        }
        return "books";
    }

    @GetMapping
    public String getAllUsers(
            Model model,
            @PageableDefault(size = 5, sort = "email") Pageable pageable
    ) {
//        Page<BookShortInfoDTO> userPage = userService.getAllUsers(pageable);
//
//        String currentSort = pageable.getSort().stream()
//                .map(order -> order.getProperty() + "," + order.getDirection().name().toLowerCase())
//                .findFirst()
//                .orElse("email,asc");
//        model.addAttribute("currentSortField", currentSort);
//
//        model.addAttribute("users", userPage.getContent());
//        model.addAttribute("currentPage", userPage.getNumber());
//        model.addAttribute("totalPages", userPage.getTotalPages());

        return "users";
    }

//    @PostMapping("/admin/users/{id}/delete")
//    public String deleteUserById(@PathVariable Long id) {
//        // userService.deleteUserById(id);
//        return "redirect:/admin/users";
//    }

    // BLOCK, UNBLOCK CLIENTS - ONLY EMPLOYEE/ADMIN

    @GetMapping("/employee/clients")
    public String getAllClients(
            Model model,
            @PageableDefault(size = 5, sort = "email") Pageable pageable
    ) {
//        Page<BookShortInfoDTO> userPage = userService.getAllClients(pageable);
//
//        String currentSort = pageable.getSort().stream()
//                .map(order -> order.getProperty() + "," + order.getDirection().name().toLowerCase())
//                .findFirst()
//                .orElse("email,asc");
//        model.addAttribute("currentSortField", currentSort);
//
//        model.addAttribute("users", userPage.getContent());
//        model.addAttribute("currentPage", userPage.getNumber());
//        model.addAttribute("totalPages", userPage.getTotalPages());

        return "users";
    }

//    @PostMapping("/employee/clients/{id}/edit")
//    public String updateBookById(
//            @PathVariable Long id,
//            @Valid @ModelAttribute("user") ClientDTO client,
//            BindingResult result,
//            Model model
//    ) {
//        client.setId(id);
//
//        if (result.hasErrors()) {
//            return "clients";
//        }
//
//        try {
//            userService.updateClientById(id, client);
//            return "redirect:/employee/clients";
//        } catch (AlreadyExistException ex) {
//            result.rejectValue("email","already.exists", ex.getMessage());
//            return "clients";
//        }
//    }
}

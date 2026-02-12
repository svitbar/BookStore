package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.user.*;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.UserInfoDetails;
import com.epam.rd.autocode.spring.project.service.ClientProfileService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.UserService;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@Controller
public class UserController {

    private final UserService userService;
    private final ClientProfileService clientProfileService;
    public final OrderService orderService;
    public final MessageSource messageSource;

    public UserController(UserService userService, ClientProfileService clientProfileService, OrderService orderService, MessageSource messageSource) {
        this.userService = userService;
        this.clientProfileService = clientProfileService;
        this.orderService = orderService;
        this.messageSource = messageSource;
    }

    @GetMapping("/signup")
    public String showSignUp(Model model) {
        model.addAttribute("user", new UserRegisterDTO());
        return "sign-up";
    }

    @PostMapping("/signup")
    public String signUpUser(
            @Valid @ModelAttribute("user") UserRegisterDTO user,
            BindingResult result,
            Model model,
            Locale locale
    ) {
        if (result.hasErrors()) {
            return "sign-up";
        }

        try {
            UserDTO userDTO = userService.addUser(user);

            model.addAttribute("user", userDTO);
            model.addAttribute("activeTab", "profile");

            return "redirect:/auth/login";
        } catch (AlreadyExistException ex) {
            String msg = messageSource.getMessage("msg.error.already.exists", null, locale);
            result.rejectValue("email","error.user", msg);
            return "sign-up";
        }
    }

    @GetMapping("/users/clients")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showManageClients(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @PageableDefault(size = 5, sort = "id") Pageable pageable,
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

    @PostMapping("/users/{clientId}/block")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String toggleAccountState(
            @PathVariable Long clientId
    ) {
        clientProfileService.toggleBlockState(clientId);

        return "redirect:/users/clients";
    }

    @GetMapping("/users/employees")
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

        if (!model.containsAttribute("employee")) {
            model.addAttribute("employee", new EmployeeRegisterDTO());
        }

        return "account";
    }

    @PostMapping("/users/employees/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addEmployee(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            @PageableDefault(size = 5, sort = "username") Pageable pageable,
            @Valid @ModelAttribute("employee") EmployeeRegisterDTO employeeDTO,
            BindingResult result,
            Model model,
            Locale locale
    ) {
        if (result.hasErrors()) {
            UserDTO user = userService.getUserByEmail(userDetails.getUsername());
            Page<UserDTO> employees = userService.getAllEmployees(pageable);

            model.addAttribute("user", user);
            model.addAttribute("employees", employees);
            model.addAttribute("activeTab", "manage-staff");
            model.addAttribute("showEmployeeForm", true);

            return "account";
        }

        try {
            userService.registerEmployee(employeeDTO);

            return "redirect:/users/employees";
        } catch (AlreadyExistException e) {
            // redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            UserDTO user = userService.getUserByEmail(userDetails.getUsername());
            Page<UserDTO> employees = userService.getAllEmployees(pageable);

            model.addAttribute("user", user);
            model.addAttribute("employees", employees);
            model.addAttribute("activeTab", "manage-staff");
            model.addAttribute("showEmployeeForm", true);
            String msg = messageSource.getMessage("msg.error.already.exists", null, locale);
            model.addAttribute("errorMessage", msg);
            return "account";
        }
    }

    @PostMapping("/users/{employeeId}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String removeEmployee(
            @PathVariable Long employeeId
    ) {
        userService.deleteUser(employeeId);

        return "redirect:/users/employees";
    }
}

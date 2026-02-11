package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.user.*;
import com.epam.rd.autocode.spring.project.model.UserInfoDetails;
import com.epam.rd.autocode.spring.project.service.ClientProfileService;
import com.epam.rd.autocode.spring.project.service.UserService;
import com.epam.rd.autocode.spring.project.utils.CookieUtils;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/account")
public class AccountController {

    private final UserService userService;
    private final ClientProfileService clientProfileService;

    public AccountController(UserService userService, ClientProfileService clientProfileService) {
        this.userService = userService;
        this.clientProfileService = clientProfileService;
    }

    @GetMapping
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

    @GetMapping("/balance")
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

    @PostMapping("/balance/add")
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

    @PostMapping("/update")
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

    @PostMapping("/password")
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

    @PostMapping("/delete")
    public String deleteUserById(
            @AuthenticationPrincipal UserInfoDetails userDetails,
            HttpServletResponse response
    ) {
        UserDTO user = userService.getUserByEmail(userDetails.getUsername());
        userService.deleteUser(user.getId());

        CookieUtils.deleteCookie("ACCESS_TOKEN", response);
        CookieUtils.deleteCookie("REFRESH_TOKEN", response);

        SecurityContextHolder.clearContext();

        return "redirect:/auth/login";
    }
}

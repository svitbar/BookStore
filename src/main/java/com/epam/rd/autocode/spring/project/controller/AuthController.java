package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.auth.AuthRequestDTO;
import com.epam.rd.autocode.spring.project.service.impl.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String showLogin(Model model) {
        model.addAttribute("user", new AuthRequestDTO());
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @Valid @ModelAttribute("user") AuthRequestDTO requestDTO,
            BindingResult result,
            HttpServletResponse response
    ) {
        if (result.hasErrors()) {
            return "login";
        }

        String jwt = authService.authenticate(requestDTO).getToken();

        Cookie cookie = new Cookie("JWT", jwt);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24);

        response.addCookie(cookie);

        return "redirect:/account";
    }

    @PostMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("JWT", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return "redirect:/auth/login";
    }
}

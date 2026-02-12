package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.auth.AuthRequestDTO;
import com.epam.rd.autocode.spring.project.dto.auth.AuthResponseDTO;
import com.epam.rd.autocode.spring.project.service.impl.AuthService;
import com.epam.rd.autocode.spring.project.utils.CookieUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@Controller
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    private final MessageSource messageSource;

    public AuthController(AuthService authService, MessageSource messageSource) {
        this.authService = authService;
        this.messageSource = messageSource;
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
            HttpServletResponse response,
            Model model,
            Locale locale
    ) {
        if (result.hasErrors()) {
            return "login";
        }

        try {
            AuthResponseDTO tokens = authService.authenticate(requestDTO);

            Cookie access = CookieUtils.addCookie("ACCESS_TOKEN", tokens.getAccessToken(), 60 * 5);
            Cookie refresh = CookieUtils.addCookie("REFRESH_TOKEN", tokens.getRefreshToken(), 7 * 24 * 3600);

            response.addCookie(access);
            response.addCookie(refresh);

            return "redirect:/account";
        } catch (BadCredentialsException e) {
            String msg = messageSource.getMessage("msg.error.login", null, locale);
            model.addAttribute("errorMessage", msg);
            return "login";
        } catch (LockedException e) {
            String msg = messageSource.getMessage("msg.error.blocked", null, locale);
            model.addAttribute("errorMessage", msg);
            return "login";
        }
    }

    @PostMapping("/logout")
    public String logout(
            HttpServletResponse response
    ) {
        CookieUtils.deleteCookie("ACCESS_TOKEN", response);
        CookieUtils.deleteCookie("REFRESH_TOKEN", response);

        SecurityContextHolder.clearContext();

        return "redirect:/auth/login";
    }

    @PostMapping("/refresh")
    public String refresh(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String refreshToken = CookieUtils.extractCookie(request, "REFRESH_TOKEN");

        if (refreshToken == null) {
            return "redirect:/auth/login";
        }

//        if (!authService.isValidRefreshToken(refreshToken)) {
//            throw new RuntimeException("Invalid Refresh Token 401");
//        }

        String newAccessToken = authService.generateAccessTokenFromRefreshToken(refreshToken);

//        AuthResponseDTO tokens = refreshTokenService.rotate(refreshToken);

        Cookie access = CookieUtils.addCookie("ACCESS_TOKEN", newAccessToken, 60 * 5);

        response.addCookie(access);
//        response.addCookie(refresh);

        return "redirect:/account";
    }
}

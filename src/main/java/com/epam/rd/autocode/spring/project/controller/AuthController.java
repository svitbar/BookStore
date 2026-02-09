package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.auth.AuthRequestDTO;
import com.epam.rd.autocode.spring.project.dto.auth.AuthResponseDTO;
import com.epam.rd.autocode.spring.project.service.impl.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.context.SecurityContextHolder;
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

        AuthResponseDTO tokens = authService.authenticate(requestDTO);

        response.addCookie(cookie("ACCESS_TOKEN", tokens.getAccessToken(), 60));
        response.addCookie(cookie("REFRESH_TOKEN", tokens.getRefreshToken(), 7 * 24 * 3600));

        return "redirect:/account";
    }

    @PostMapping("/logout")
    public String logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String refreshToken = extractCookie(request, "REFRESH_TOKEN");

        if (refreshToken != null) {
            // refreshTokenService.revoke(refreshToken);
            System.out.println("refresh is null");
        }

        deleteCookie("ACCESS_TOKEN", response);
        deleteCookie("REFRESH_TOKEN", response);

        SecurityContextHolder.clearContext();

        return "redirect:/auth/login";
    }

    @PostMapping("/refresh")
    public String refresh(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String refreshToken = extractCookie(request, "REFRESH_TOKEN");

        if (refreshToken == null) {
            return "redirect:/auth/login";
        }

        if (!authService.isValidRefreshToken(refreshToken)) {
            throw new RuntimeException("Invalid Refresh Token 401");
        }

        String newAccessToken = authService.generateAccessTokenFromRefreshToken(refreshToken);

        //AuthResponseDTO tokens = refreshTokenService.rotate(refreshToken);

        Cookie access = new Cookie("ACCESS_TOKEN", newAccessToken);
        access.setHttpOnly(true);
        access.setPath("/");
        access.setMaxAge(60);
//
//        Cookie refresh = new Cookie("REFRESH_TOKEN", tokens.getRefreshToken());
//        refresh.setHttpOnly(true);
//        refresh.setPath("/");
//        refresh.setMaxAge(60 * 60 * 24 * 7);
//
        response.addCookie(access);
    //        response.addCookie(refresh);

        return "redirect:/account";
    }

    private Cookie cookie(String type, String token, int maxAge) {
        Cookie c = new Cookie(type, token);
        c.setHttpOnly(true);
        c.setPath("/");
        c.setMaxAge(maxAge);
        return c;
    }

    private void deleteCookie(String name, HttpServletResponse response) {
        Cookie cookie = new Cookie(name, null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    private String extractCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return null;

        for (Cookie cookie : request.getCookies()) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }


//    @PostMapping("/refresh")
//    public String refresh(HttpServletRequest request, HttpServletResponse response) {
//        String refreshToken = null;
//
//        if (request.getCookies() != null) {
//            for (Cookie cookie : request.getCookies()) {
//                if ("REFRESH_TOKEN".equals(cookie.getName())) {
//                    refreshToken = cookie.getValue();
//                }
//            }
//        }
//
//        if (refreshToken == null) {
//            return "redirect:/auth/login";
//        }
//
//        AuthResponseDTO authResponse = refreshTokenService.refresh(refreshToken);
//
//        Cookie accessCookie = new Cookie("ACCESS_TOKEN", authResponse.getAccessToken());
//        accessCookie.setHttpOnly(true);
//        accessCookie.setPath("/");
//        accessCookie.setMaxAge(60 * 15);
//
//        response.addCookie(accessCookie);
//
//        return "redirect:/account";
//    }
}

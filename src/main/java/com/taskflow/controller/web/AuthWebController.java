package com.taskflow.controller.web;

import com.taskflow.dto.request.RegisterRequest;
import com.taskflow.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// @Controller (sem @Rest): retorna nome de template Thymeleaf
@Controller
@RequiredArgsConstructor
public class AuthWebController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";  // templates/auth/login.html
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        // Model: passa dados para o template Thymeleaf
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult,  // Erros de validação
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "auth/register";  // Volta ao form com erros
        }

        try {
            authService.register(request);
            // Flash attribute: persiste mensagem no redirect
            redirectAttributes.addFlashAttribute("successMessage",
                    "Cadastro realizado! Faça login para continuar.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register";
        }
    }
}

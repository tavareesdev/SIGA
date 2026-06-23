package com.exemplo.crud.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login(Model model, String error, String logout) {
        if (error != null) {
            model.addAttribute("error", "Email ou senha inválidos!");
        }

        if (logout != null) {
            model.addAttribute("message", "Você foi desconectado com sucesso!");
        }

        return "login";
    }

    @GetMapping("/acesso-negado")
    public String acessoNegado(Model model) {
        model.addAttribute("error", "Você não tem permissão para acessar esta página!");
        return "acesso-negado";
    }
}
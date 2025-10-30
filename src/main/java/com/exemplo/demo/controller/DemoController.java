package com.exemplo.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    @GetMapping("/public")
    public String publicAccess() {
        return "Acesso público";
    }

    @GetMapping("/user")
    public String userAccess() {
        return "Acesso autenticado";
    }

    @GetMapping("/admin")
    public String adminAccess() {
        return "Acesso restrito a admins";
    }
}

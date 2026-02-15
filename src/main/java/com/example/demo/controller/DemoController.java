package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.Repository.UserRepository;
import com.example.demo.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class DemoController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    // --- Tes pages existantes ---
    //@GetMapping("/login")
    // public String login() {
    // return "login";
    // }

    // @GetMapping("/hello")
    // public String hello() {
    //  return "hello";
    // }

    // --- Nouvelles fonctions pour React et l'Email ---

    @GetMapping("/profile")
    @ResponseBody // Utilise ResponseBody pour envoyer du texte au lieu d'une page HTML
    public String profile(@AuthenticationPrincipal OidcUser user) {
        return "Bonjour " + user.getPreferredUsername() +
                "<br>Email: " + user.getEmail() +
                "<br>Roles: " + user.getAuthorities();
    }

    // 1. Lister les utilisateurs en attente pour ton Front React
    @GetMapping("/api/admin/pending")
    @ResponseBody
    public List<User> getPendingUsers() {
        return userRepository.findAll().stream()
                .filter(u -> !u.isApproved())
                .toList();
    }

    // 2. Action d'approbation (Change la DB + Envoie l'Email)
    @PutMapping("/api/admin/approve/{id}")
    @ResponseBody
    public ResponseEntity<String> approveUser(@PathVariable Long id) {
        return userRepository.findById(id).map(user -> {
            user.setApproved(true);
            userRepository.save(user);

            // On utilise ton EmailService ici
            emailService.envoyerEmail(
                    user.getEmail(),
                    "Lmoqef : Votre compte est validé !",
                    "Bonjour " + user.getUsername() + ", votre profil a été accepté. Bienvenue !"
            );

            return ResponseEntity.ok("Utilisateur approuvé.");
        }).orElse(ResponseEntity.notFound().build());
    }

    // 3. Action de refus (Supprime de la DB + Envoie l'Email)
    @DeleteMapping("/api/admin/reject/{id}")
    @ResponseBody
    public ResponseEntity<String> rejectUser(@PathVariable Long id) {
        return userRepository.findById(id).map(user -> {
            String email = user.getEmail();
            String name = user.getUsername();

            userRepository.delete(user);

            emailService.envoyerEmail(email, "Inscription Lmoqef", "Désolé " + name + ", votre profil n'a pas été retenu.");

            return ResponseEntity.ok("Utilisateur refusé.");
        }).orElse(ResponseEntity.notFound().build());
    }
}
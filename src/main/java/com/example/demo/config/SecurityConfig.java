package com.example.demo.config;

// IMPORTS INDISPENSABLES
import com.example.demo.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories; // <-- L'IMPORT MANQUANT
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration //annotation indique à Spring que cette classe est une source de configuration
@EnableWebSecurity //Elle permet à votre classe de personnaliser les règles d'accès (qui peut voir quoi).
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean //Elle dit à Spring : "Exécute cette méthode, prends l'objet qu'elle retourne, et garde-le dans ta boîte à outils (le Contexte)."
    public PasswordEncoder passwordEncoder() {
        // Cette usine permet de gérer plusieurs formats, dont le texte clair
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Désactive CSRF pour le développement
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/error", "/images/**","/static/**", "/css/**").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/hello", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}
//La SecurityFilterChain est le composant le plus important de Spring Security.
// On peut l'imaginer comme une chaîne de douaniers (des filtres)
// postés à l'entrée de ton application.
// Chaque requête qui arrive doit passer par ces filtres avant d'atteindre ton contrôleur.
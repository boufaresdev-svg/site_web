package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.User;
import com.example.SMS2I.Entity.authrequest;
import com.example.SMS2I.Entity.authresponse;
import com.example.SMS2I.Repository.UserRepository;
import com.example.SMS2I.Services.AuthService;
import com.example.SMS2I.Services.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<authresponse> login(@Valid @RequestBody authrequest request) {
        authresponse response = authService.authenticate(request);
        return ResponseEntity.ok(response);
    }


    @PostMapping("/sendresettoken")
    public ResponseEntity<String> sendResetToken(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            userRepository.save(user);

            String encodedToken = URLEncoder.encode(token, StandardCharsets.UTF_8);
            String link = "https://www.sms2i.com.tn/password?token=" + encodedToken;

            // Email HTML
            String subject = "🔑 Réinitialisation de votre mot de passe";
            String content = """
            <html>
            <body style="font-family: Arial, sans-serif; background-color: #f8f9fa; padding: 20px;">
                <div style="max-width: 600px; margin: auto; background: white; padding: 20px; border-radius: 8px; border: 1px solid #ddd;">
                    <h2 style="color: #007BFF;">Bonjour %s 👋</h2>
                    <p>Nous avons reçu une demande de réinitialisation de votre mot de passe.</p>
                    <p>Pour définir un nouveau mot de passe, cliquez sur le bouton ci-dessous :</p>
                    <p style="text-align: center;">
                        <a href="%s" style="background-color: #007BFF; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px;">
                            Réinitialiser mon mot de passe
                        </a>
                    </p>
                    <p>Ou copiez-collez ce lien dans votre navigateur :</p>
                    <p style="word-break: break-all; color: #555;">%s</p>
                    <hr>
                    <p style="font-size: 12px; color: #888;">
                        Si vous n'avez pas demandé cette réinitialisation, vous pouvez ignorer cet email.
                    </p>
                    <p><strong>Groupe SMS2I</strong></p>
                </div>
            </body>
            </html>
            """.formatted(
                    escapeHtml(user.getFullName()),
                    escapeHtml(link),
                    escapeHtml(link)
            );

            emailService.sendEmail(email, subject, content); // <== méthode HTML
        }

        return ResponseEntity
                .ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body("Lien envoyé si l'email est valide.");
    }

    private String escapeHtml(String input) {
        return input == null ? "" : input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }

    @PostMapping("/resetpassword")
    public ResponseEntity<String> resetPassword(@RequestBody Map<String, String> payload) {
        String token = payload.get("token");
        String newPassword = payload.get("newPassword");

        if (token == null || newPassword == null || newPassword.length() < 6) {
            return ResponseEntity.badRequest().body("Token ou mot de passe invalide.");
        }

        Optional<User> userOpt = userRepository.findByResetToken(token);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Token invalide ou expiré.");
        }

        User user = userOpt.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        userRepository.save(user);

        return ResponseEntity.ok("Mot de passe mis à jour avec succès.");
    }




}

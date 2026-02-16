package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.Notification;
import com.example.SMS2I.Entity.User;
import com.example.SMS2I.Repository.NotificationRepository;
import com.example.SMS2I.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService mailSender;

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * Vérifie si un email est déjà utilisé.
     */
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Enregistre un nouvel utilisateur avec rôle "user" et resetToken par défaut.
     */
    public User register(User user) {
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("user");
        }

        // ✅ Génération du resetToken
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        System.out.println("Reset token généré : " + token);

        // ✅ Hash du mot de passe
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // ✅ Enregistrement dans la base
        User savedUser = userRepository.save(user);

        // ✅ Envoi d'email
        sendRegistrationEmail(savedUser);

        // ✅ Enregistrement notification
        createUserNotification(savedUser);

        return savedUser;
    }

    /**
     * Envoie un e-mail de bienvenue en HTML via EmailService.
     */
    private void sendRegistrationEmail(User user) {
        String subject = "🎉 Bienvenue sur la plateforme SMS2I !";

        String content = """
        <html>
        <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
            <div style="max-width: 600px; margin: auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px;">
                <h2 style="color: #4CAF50;">Bienvenue, %s 👋</h2>
                <p>Merci pour votre inscription sur notre site web.</p>
                <p>Votre compte a été créé avec succès avec le rôle : <strong>%s</strong>.</p>
                
                <br>
                <p style="font-size: 14px; color: #666;">Vous pouvez dès à présent vous connecter à votre compte et profiter de tous nos services.</p>
                <hr style="margin: 20px 0; border: none; border-top: 1px solid #ddd;">
                <p>Bien cordialement,<br>
                <strong>Groupe SMS2I</strong></p>
            </div>
        </body>
        </html>
        """.formatted(
                escapeHtml(user.getFullName()),
                escapeHtml(user.getRole())
        );

        mailSender.sendEmail(user.getEmail(), subject, content);
    }

    /**
     * Crée une notification de nouvel utilisateur.
     */
    private void createUserNotification(User user) {
        Notification notif = new Notification();
        notif.setMessage("👤 Nouveau compte créé : " + user.getFullName());
        notif.setType("utilisateur");
        notif.setCreatedAt(new Date());
        notif.setSeen(false);
        notificationRepository.save(notif);
    }

    private String escapeHtml(String input) {
        return input == null ? "" : input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }


    /**
     * Récupère un utilisateur par ID.
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Met à jour un utilisateur existant.
     */
    public Optional<User> updateUser(Long id, User updatedUser) {
        return userRepository.findById(id).map(user -> {
            user.setNom(updatedUser.getNom());
            user.setPrenom(updatedUser.getPrenom());
            user.setEmail(updatedUser.getEmail());
            if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
            }
            user.setRole(updatedUser.getRole());
            return userRepository.save(user);
        });
    }

    /**
     * Supprime un utilisateur par ID.
     */
    public boolean deleteUserById(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        } else {
            return false;
        }
    }

    /**
     * Récupère tous les utilisateurs.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}

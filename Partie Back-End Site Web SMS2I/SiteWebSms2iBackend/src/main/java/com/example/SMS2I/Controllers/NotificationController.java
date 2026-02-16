package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.Notification;
import com.example.SMS2I.Repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;

    /**
     * Récupère toutes les notifications.
     */
    @GetMapping("/all")
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    /**
     * Récupère les notifications non vues.
     */
    @GetMapping("/unseen")
    public List<Notification> getUnseenNotifications() {
        return notificationRepository.findAll().stream()
                .filter(n -> !n.isSeen())
                .toList();
    }

    /**
     * Marque une notification comme vue.
     */
    @PutMapping("/markAsSeen/{id}")
    public void markAsSeen(@PathVariable Long id) {
        notificationRepository.findById(id).ifPresent(notif -> {
            notif.setSeen(true);
            notificationRepository.save(notif);
        });
    }

    /**
     * Supprime une notification par ID.
     */
    @DeleteMapping("/delete/{id}")
    public void deleteNotification(@PathVariable Long id) {
        notificationRepository.deleteById(id);
    }
}

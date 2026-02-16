package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.DemandeMaquette;
import com.example.SMS2I.Entity.Notification;
import com.example.SMS2I.Repository.DemandeMaquetteRepository;
import com.example.SMS2I.Repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DemandeMaquetteService {

    private final DemandeMaquetteRepository repository;
    private final EmailService emailService;
    private final NotificationRepository notificationRepository;

    public DemandeMaquette save(DemandeMaquette demande) {
        DemandeMaquette saved = repository.save(demande);

        // ✅ Envoi email en HTML
        if (saved.getEmail() != null && !saved.getEmail().isBlank()) {
            try {
                String subject = "✅ Confirmation de votre demande de maquette";

                String htmlContent = """
                    <html>
                      <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
                        <div style="max-width: 600px; margin: auto; border: 1px solid #ddd; padding: 20px; border-radius: 8px;">
                          <h2 style="color: #0066cc;">Demande de Maquette Reçue ✅</h2>
                          <p>Bonjour <strong>%s</strong>,</p>
                          <p>Nous avons bien reçu votre demande de maquette.</p>
                          <p>Notre équipe vous contactera très prochainement pour discuter de votre projet.</p>
                          <p style="margin-top: 30px;">Merci pour votre confiance.</p>
                          <p style="color: #888;">— L'équipe <strong>SMS2I</strong></p>
                        </div>
                      </body>
                    </html>
                    """.formatted(saved.getNomComplet());

                emailService.sendEmail(saved.getEmail(), subject, htmlContent);
            } catch (Exception e) {
                System.err.println("❌ Erreur lors de l'envoi de l'email : " + e.getMessage());
            }
        }

        // ✅ Notification interne
        try {
            Notification notif = new Notification();
            notif.setMessage("📨 Nouvelle demande de maquette envoyée par " + saved.getNomComplet());
            notif.setType("demande_maquette");
            notif.setCreatedAt(new Date());
            notif.setSeen(false);
            notificationRepository.save(notif);
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la sauvegarde de la notification : " + e.getMessage());
        }

        return saved;
    }
    public List<DemandeMaquette> findAll() {
        return repository.findAll();
    }

    public Optional<DemandeMaquette> findById(Long id) {
        return repository.findById(id);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}

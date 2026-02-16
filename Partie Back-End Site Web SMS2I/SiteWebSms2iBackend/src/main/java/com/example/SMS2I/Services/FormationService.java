package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.Formation;
import com.example.SMS2I.Entity.FormationsParTypeDTO;
import com.example.SMS2I.Entity.StatutFormation;
import com.example.SMS2I.Repository.FormationRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FormationService {

    private final FormationRepository repository;
    private final EmailService emailService;

    // Adresse de l'admin à configurer ou à injecter dynamiquement
    private final String ADMIN_EMAIL = "${spring.mail.from}";

    public FormationService(FormationRepository repository, EmailService emailService) {
        this.repository = repository;
        this.emailService = emailService;
    }

    public Formation saveRequest(Formation request) {
        request.setStatut(StatutFormation.EN_ATTENTE); // Statut initial
        Formation saved = repository.save(request);

        String nomEsc    = escapeHtml(request.getNom());
        String prenomEsc = escapeHtml(request.getPrenom());
        String titreEsc  = escapeHtml(request.getTitre());
        String emailEsc  = escapeHtml(request.getEmail());
        String telEsc    = escapeHtml(request.getTelephone());

        // Email brut pour envoi (pas échappé)
        String recipientEmail = request.getEmail() == null ? "" : request.getEmail().trim();

        // ======================
        // Email à l'administration
        // ======================
        String adminSubject = "📥 Nouvelle proposition de formation reçue";
        String adminBody = """
        <html>
        <body style="font-family: Arial, sans-serif; color:#333; line-height:1.6;">
          <h2>Nouvelle proposition de formation</h2>
          <p>Une nouvelle formation a été proposée :</p>
          <ul>
            <li><strong>Proposé par :</strong> %s %s</li>
            <li><strong>Email :</strong> %s</li>
            <li><strong>Téléphone :</strong> %s</li>
            <li><strong>Titre :</strong> %s</li>
          </ul>
        </body>
        </html>
        """.formatted(nomEsc, prenomEsc, emailEsc, telEsc, titreEsc);

        try {
            emailService.sendEmail(ADMIN_EMAIL, adminSubject, adminBody);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ======================
        // Email de confirmation utilisateur
        // ======================
        String userSubject = "✅ Merci pour votre proposition de formation";
        String userBody = """
        <html>
        <body style="font-family: Arial, sans-serif; color:#333; line-height:1.6;">
          <p>Bonjour %s,</p>
          <p>Merci pour votre proposition de formation intitulée : <strong>%s</strong>.</p>
          <p>Votre demande a bien été enregistrée et est en cours d’analyse par notre équipe.</p>
          <p>Vous recevrez un email dès que nous aurons statué sur votre demande.</p>
          <br>
          <p>Cordialement,<br><strong>Groupe SMS2I</strong></p>
        </body>
        </html>
        """.formatted(prenomEsc, titreEsc);

        try {
            if (!recipientEmail.isBlank()) {
                emailService.sendEmail(recipientEmail, userSubject, userBody);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return saved;
    }

    private String escapeHtml(String input) {
        return input == null ? "" : input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }



    public List<Formation> getAll() {
        return repository.findAll();
    }

    public Optional<Formation> getById(Long id) {
        return repository.findById(id);
    }

    public Formation updateRequest(Long id, Formation updatedRequest) {
        return repository.findById(id).map(existing -> {
            existing.setNom(updatedRequest.getNom());
            existing.setPrenom(updatedRequest.getPrenom());
            existing.setEmail(updatedRequest.getEmail());
            existing.setTelephone(updatedRequest.getTelephone());
            existing.setFormationType(updatedRequest.getFormationType());
            existing.setTheme(updatedRequest.getTheme());
            existing.setDescription(updatedRequest.getDescription());
            existing.setParticipants(updatedRequest.getParticipants());
            existing.setProposerPrix(updatedRequest.getProposerPrix());
            existing.setStatut(updatedRequest.getStatut());
            existing.setTitre(updatedRequest.getTitre());
            existing.setDuree(updatedRequest.getDuree());
            existing.setCertificat(updatedRequest.getCertificat());
            existing.setTechnologie(updatedRequest.getTechnologie());
            existing.setFormateur(updatedRequest.getFormateur());
            return repository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Demande non trouvée avec l'id : " + id));
    }

    public void deleteRequest(Long id) {
        repository.deleteById(id);
    }

    public FormationsParTypeDTO getFormationsConfirmesGroupes() {
        List<Formation> inter = repository.findByStatutAndFormationType(StatutFormation.CONFIRMEE, "Inter");
        List<Formation> intra = repository.findByStatutAndFormationType(StatutFormation.CONFIRMEE, "Intra");
        List<Formation> univ = repository.findByStatutAndFormationType(StatutFormation.CONFIRMEE, "Universitaire");
        return new FormationsParTypeDTO(inter, intra, univ);
    }

    public List<String> getAllTypes() {
        return repository.findDistinctTypes();
    }

    /**
     * Retourne la liste des formations pour un type donné.
     */
    public List<Formation> getByType(String type) {
        return repository.findByFormationTypeIgnoreCaseAndStatut(type, StatutFormation.CONFIRMEE);
    }






}

package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.Formation;
import com.example.SMS2I.Entity.InscriptionFormation;
import com.example.SMS2I.Entity.Notification;
import com.example.SMS2I.Entity.PaiementFormation;
import com.example.SMS2I.Repository.FormationRepository;
import com.example.SMS2I.Repository.InscriptionFormationRepository;
import com.example.SMS2I.Repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class InscriptionFormationService {

    private final InscriptionFormationRepository inscriptionRepo;
    private final NotificationRepository notificationRepository;
    private final FormationRepository formationRepo;
    private final EmailService emailService;

    public InscriptionFormationService(
            InscriptionFormationRepository inscriptionRepo,
            NotificationRepository notificationRepository,
            FormationRepository formationRepo,
            EmailService emailService
    ) {
        this.inscriptionRepo = inscriptionRepo;
        this.notificationRepository = notificationRepository;
        this.formationRepo = formationRepo;
        this.emailService = emailService;
    }

    // 🔁 Récupérer toutes les inscriptions
    public List<InscriptionFormation> findAll() {
        return inscriptionRepo.findAll();
    }

    // 🔁 Récupérer une inscription par ID
    public Optional<InscriptionFormation> findById(Long id) {
        return inscriptionRepo.findById(id);
    }

    // ✅ Sauvegarder une inscription (état = EN_ATTENTE_DE_PAIEMENT)
    public InscriptionFormation save(InscriptionFormation dto) {
        // 📌 Attacher la formation à l'inscription
        if (dto.getFormation() != null && dto.getFormation().getId() != null) {
            Formation formation = formationRepo.findById(dto.getFormation().getId())
                    .orElseThrow(() -> new RuntimeException("Formation non trouvée avec l'ID : " + dto.getFormation().getId()));
            dto.setFormation(formation);
            dto.setFormationTitre(formation.getTitre());

            // 🔄 Incrémenter le nombre d'inscriptions
            Long current = formation.getNombreInscription() != null ? formation.getNombreInscription() : 0L;
            formation.setNombreInscription(current + 1);
            formationRepo.save(formation);
        } else {
            throw new RuntimeException("Aucune formation associée à l'inscription");
        }

        // 🟡 État initial de l'inscription
        dto.setEtat(PaiementFormation.EN_ATTENTE_DE_PAIEMENT);

        // 💾 Enregistrement de l'inscription
        InscriptionFormation saved = inscriptionRepo.save(dto);

        // 🔔 Notification système
        Notification notif = new Notification();
        notif.setMessage("👤 Nouvelle inscription à la formation \"" +
                saved.getFormation().getTitre() + "\" par " +
                saved.getPrenom() + " " + saved.getNom());
        notif.setType("formation");
        notif.setCreatedAt(new Date());
        notif.setSeen(false);
        notificationRepository.save(notif);

        // 📧 Email HTML : respecter les retours à la ligne
        String formationTitre = saved.getFormation() != null ? saved.getFormation().getTitre() : "Formation";

        String messageTexte = """
        Bonjour %s %s,

        Merci pour votre inscription à la formation : "%s".

        Votre demande a bien été prise en compte. Votre inscription est actuellement en attente de paiement.

        Vous serez contacté prochainement pour les modalités de règlement.

        Cordialement,
        L'équipe SMS2I
        """.formatted(
                escapeHtml(saved.getPrenom()),
                escapeHtml(saved.getNom()),
                escapeHtml(formationTitre)
        );

        // On envoie du HTML léger qui préserve les sauts de ligne
        String htmlContent = """
        <html>
          <body style="font-family: Arial, sans-serif;">
            <div style="white-space: pre-line;">%s</div>
          </body>
        </html>
        """.formatted(messageTexte);

        String sujet = "📝 Inscription en attente de paiement - " + formationTitre;

        // ⚠️ Cette méthode doit envoyer un MIME type text/html
        emailService.sendEmail(saved.getEmail(), sujet, htmlContent);

        return saved;
    }


    // ✅ Confirmer le paiement manuellement (admin)
    public void confirmerPaiement(Long inscriptionId) {
        InscriptionFormation inscription = inscriptionRepo.findById(inscriptionId)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));
        inscription.setEtat(PaiementFormation.PAIEMENT_CONFIRME);
        inscriptionRepo.save(inscription);
    }


    // 🗑 Supprimer une inscription
    public void delete(Long id) {
        InscriptionFormation inscription = inscriptionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));

        Formation formation = inscription.getFormation();
        if (formation != null && formation.getNombreInscription() != null) {
            Long current = formation.getNombreInscription();
            formation.setNombreInscription(Math.max(0, current - 1));
            formationRepo.save(formation);
        }

        inscriptionRepo.deleteById(id);
    }

    public InscriptionFormation update(Long id, InscriptionFormation updatedData) {
        // 🔍 Récupérer l'inscription existante
        InscriptionFormation existing = inscriptionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée avec l'ID : " + id));

        // ✅ Vérifier changement d'état de paiement
        boolean etatConfirmé = updatedData.getEtat() == PaiementFormation.PAIEMENT_CONFIRME;
        boolean etaitEnAttente = existing.getEtat() == PaiementFormation.EN_ATTENTE_DE_PAIEMENT;

        // 🔄 Mettre à jour les champs
        existing.setNom(updatedData.getNom());
        existing.setPrenom(updatedData.getPrenom());
        existing.setEmail(updatedData.getEmail());
        existing.setTelephone(updatedData.getTelephone());
        existing.setEtat(updatedData.getEtat());

        InscriptionFormation saved = inscriptionRepo.save(existing);

        // ✅ Envoi d'email si l’état est passé à "confirmé"
        if (etaitEnAttente && etatConfirmé) {
            String formationTitre = saved.getFormation() != null
                    ? escapeHtml(saved.getFormation().getTitre())
                    : "Formation";

            String messageEmail = """
            Bonjour %s %s,

            Nous vous confirmons la validation de votre inscription à la formation : "%s".

            Votre paiement a bien été pris en compte. Vous recevrez prochainement plus d’informations.

            Cordialement,
            Groupe SMS2I
            """.formatted(
                    escapeHtml(saved.getPrenom()),
                    escapeHtml(saved.getNom()),
                    formationTitre
            );

            String sujetEmail = "✅ Confirmation de paiement - " + formationTitre;

            // ✅ Conversion en HTML avec respect des sauts de ligne
            String htmlContent = """
            <html>
              <body style="font-family: Arial, sans-serif;">
                <div style="white-space: pre-line;">%s</div>
              </body>
            </html>
            """.formatted(messageEmail);

            emailService.sendEmail(saved.getEmail(), sujetEmail, htmlContent);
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



}

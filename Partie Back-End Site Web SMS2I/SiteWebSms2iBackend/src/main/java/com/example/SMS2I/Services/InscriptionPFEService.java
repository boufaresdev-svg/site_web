package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.InscriptionPFE;
import com.example.SMS2I.Entity.Notification;
import com.example.SMS2I.Entity.PaiementPFE;
import com.example.SMS2I.Entity.SujetPFE;
import com.example.SMS2I.Repository.InscriptionPFERepository;
import com.example.SMS2I.Repository.NotificationRepository;
import com.example.SMS2I.Repository.SujetPFERepository;
import com.example.SMS2I.Services.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InscriptionPFEService {

    @Autowired
    private InscriptionPFERepository inscriptionRepo;

    @Autowired
    private SujetPFERepository sujetRepo;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private EmailService emailService;

    // 🔵 GET ALL
    public List<InscriptionPFE> getAllInscriptions() {
        return inscriptionRepo.findAll();
    }

    // 🔵 GET BY ID
    public Optional<InscriptionPFE> getInscriptionById(int id) {
        return inscriptionRepo.findById(id);
    }

    // 🟢 CREATE INSCRIPTION + INCRÉMENTER nombreInscription + ENVOI MAIL + NOTIF
    public Optional<InscriptionPFE> createInscription(Long sujetId, InscriptionPFE inscription) {
        Optional<SujetPFE> sujetOpt = sujetRepo.findById(sujetId);
        if (sujetOpt.isEmpty()) return Optional.empty();

        SujetPFE sujet = sujetOpt.get();

        // Lier le sujet à l'inscription
        inscription.setSujet(sujet);
        inscription.setSujetTitre(sujet.getTitre());
        inscription.setEtat(PaiementPFE.CONTACTEZ_ADMINISTRATION_DE_SMS2I_POUR_EFFECTUER_LE_PAIEMENT);

        // Enregistrement
        InscriptionPFE savedInscription = inscriptionRepo.save(inscription);

        // Incrémentation
        sujet.setNombreInscription(sujet.getNombreInscription() + 1);
        sujetRepo.save(sujet);

        // ✅ Email HTML
        try {
            String htmlContent = """
            <html>
            <body>
                <h2>Bonjour %s %s,</h2>
                <p>Votre inscription pour le sujet de PFE suivant a bien été enregistrée :</p>
                <p><strong>📌 Sujet :</strong> %s</p>
                <p><strong>📅 Date :</strong> %s</p>
                <p>🧾 Merci de contacter l'administration de SMS2I pour effectuer le paiement.</p>
                <br>
                <p>Cordialement,<br><strong>Groupe SMS2I</strong></p>
            </body>
            </html>
        """.formatted(
                    escapeHtml(savedInscription.getPrenom()),
                    escapeHtml(savedInscription.getNom()),
                    escapeHtml(sujet.getTitre()),
                    java.time.LocalDate.now()
            );

            emailService.sendEmail(savedInscription.getEmail(), "✅ Inscription PFE enregistrée", htmlContent);
        } catch (Exception e) {
            System.err.println("Erreur envoi email : " + e.getMessage());
        }

        // ✅ Notification
        try {
            Notification notif = new Notification();
            notif.setMessage("📝 Nouvelle inscription PFE par " +
                    savedInscription.getPrenom() + " " + savedInscription.getNom());
            notif.setType("inscription");
            notif.setCreatedAt(new java.util.Date());
            notif.setSeen(false);
            notificationRepository.save(notif);
        } catch (Exception e) {
            System.err.println("Erreur notification : " + e.getMessage());
        }

        return Optional.of(savedInscription);
    }

    private String escapeHtml(String input) {
        return input == null ? "" : input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }

    // 🟡 UPDATE
    public Optional<InscriptionPFE> updateInscription(int id, InscriptionPFE updated) {
        return inscriptionRepo.findById(id).map(inscription -> {
            var ancienEtat = inscription.getEtat(); // enum ou null

            // 🔄 Mise à jour des champs
            inscription.setNom(updated.getNom());
            inscription.setPrenom(updated.getPrenom());
            inscription.setTelephone(updated.getTelephone());
            inscription.setEmail(updated.getEmail());
            inscription.setClasse(updated.getClasse());
            inscription.setSpecialite(updated.getSpecialite());
            inscription.setEtat(updated.getEtat());

            InscriptionPFE saved = inscriptionRepo.save(inscription);

            // ✅ Envoi email seulement si changement d'état vers "PAIEMENT_CONFIRMÉ_AVEC_SUCCÈS"
            if (ancienEtat != updated.getEtat() && updated.getEtat() != null
                    && "PAIEMENT_CONFIRMÉ_AVEC_SUCCÈS".equals(updated.getEtat().name())) {

                String sujetEmail = "✅ Paiement confirmé - Bienvenue dans le stage PFE";

                String corpsTexte = """
                Bonjour %s %s,

                Nous vous confirmons que votre paiement a bien été reçu.
                🎉 Bienvenue dans le programme de stage PFE chez SMS2I.

                Si vous avez des questions, n'hésitez pas à nous contacter.

                Cordialement,
                L'équipe SMS2I
                """.formatted(
                        escapeHtml(saved.getPrenom()),
                        escapeHtml(saved.getNom())
                );

                // HTML simple qui préserve les sauts de ligne
                String corpsHtml = """
                <html>
                  <body style="font-family: Arial, sans-serif;">
                    <div style="white-space: pre-line;">%s</div>
                  </body>
                </html>
                """.formatted(corpsTexte);

                // ⚠️ Méthode qui envoie bien du text/html
                emailService.sendEmail(saved.getEmail(), sujetEmail, corpsHtml);
            }

            return saved;
        });
    }


    public boolean deleteInscription(int id) {
        if (inscriptionRepo.existsById(id)) {
            // Récupérer l'inscription pour accéder au sujet
            Optional<InscriptionPFE> optInscription = inscriptionRepo.findById(id);
            if (optInscription.isPresent()) {
                InscriptionPFE inscription = optInscription.get();
                SujetPFE sujet = inscription.getSujet();

                // Mettre à jour le nombre d'inscriptions (exemple : décrémenter)
                sujet.setNombreInscription(sujet.getNombreInscription() - 1);

                sujetRepo.save(sujet);

                // Supprimer l'inscription
                inscriptionRepo.deleteById(id);
                return true;
            }
        }
        return false;
    }
    }


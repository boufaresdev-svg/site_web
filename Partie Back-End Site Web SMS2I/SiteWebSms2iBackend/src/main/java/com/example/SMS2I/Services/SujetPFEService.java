package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.Notification;
import com.example.SMS2I.Entity.StatutSujet;
import com.example.SMS2I.Entity.SujetPFE;
import com.example.SMS2I.Entity.SujetsParTypeDTO;
import com.example.SMS2I.Repository.NotificationRepository;
import com.example.SMS2I.Repository.SujetPFERepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class SujetPFEService {

    private final SujetPFERepository repo;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    private final String uploadDir = "uploads/pfe/";

    public SujetPFEService(SujetPFERepository repo,
                           NotificationRepository notificationRepository,
                           EmailService emailService) {
        this.repo = repo;
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

    public SujetPFE save(SujetPFE sujet, MultipartFile file) throws IOException {
        // 📁 Upload fichier (sécurisé)
        if (file != null && !file.isEmpty()) {
            Path uploadPath = Paths.get(uploadDir); // ex: "/var/app/uploads/sujets/"
            Files.createDirectories(uploadPath);

            String original = file.getOriginalFilename();
            String safeOriginal = sanitizeFilename(original); // évite path traversal et caractères louches
            String fileName = System.currentTimeMillis() + "_" + (safeOriginal != null ? safeOriginal : "fichier");

            Path path = uploadPath.resolve(fileName).normalize();
            Files.write(path, file.getBytes());

            sujet.setFileName(fileName);
        }

        // 🟡 Valeurs par défaut
        sujet.setStatut(StatutSujet.EN_ATTENTE);
        if (sujet.getPrixEncadrement() == null || sujet.getPrixEncadrement().isBlank()) {
            sujet.setPrixEncadrement("proposer par administrateur");
        }

        // 💾 Enregistrement
        SujetPFE saved = repo.save(sujet);

        // ✅ Email HTML
        try {
            String prenom = escapeHtml(saved.getPrenom());
            String titre = escapeHtml(saved.getTitre());
            String fichier = escapeHtml(saved.getFileName() != null ? saved.getFileName() : "Aucun");
            String statut = escapeHtml(saved.getStatut() != null ? saved.getStatut().name() : "EN_ATTENTE");
            String prix = escapeHtml(saved.getPrixEncadrement());

            String htmlContent = """
            <html>
              <body style="font-family: Arial, sans-serif; background:#f8f9fa; padding:16px;">
                <div style="max-width:620px; margin:auto; background:#ffffff; padding:20px; border:1px solid #e6e6e6; border-radius:8px;">
                  <h2 style="margin-top:0;">Bonjour %s 👋</h2>
                  <p>Nous avons bien reçu votre proposition de sujet de PFE intitulée :</p>
                  <blockquote style="margin:12px 0; padding-left:12px; border-left:3px solid #e0e0e0;">
                    <strong>%s</strong>
                  </blockquote>
                  <p>📂 Fichier joint : <strong>%s</strong></p>
                  <p>🕒 Statut : <strong>%s</strong></p>
                  <p>💰 Prix d'encadrement : <em>%s</em></p>
                  <p style="margin-top:16px;">Votre demande est actuellement en attente de validation par l'administration.</p>
                  <hr style="border:none; border-top:1px solid #eee; margin:16px 0;">
                  <p style="margin:0;">Cordialement,<br><strong>Groupe SMS2I</strong></p>
                </div>
              </body>
            </html>
            """.formatted(prenom, titre, fichier, statut, prix);

            // ⚠️ Méthode HTML (Content-Type: text/html; charset=UTF-8)
            emailService.sendEmail(saved.getEmail(), "📥 Sujet PFE soumis avec succès", htmlContent);

        } catch (Exception e) {
            System.err.println("Erreur envoi email : " + e.getMessage());
        }

        // ✅ Notification
        try {
            createSujetNotification(saved);
        } catch (Exception e) {
            System.err.println("Erreur notification : " + e.getMessage());
        }

        return saved;
    }

    /** Nettoie le nom de fichier : retire répertoires et caractères non souhaités. */
    private String sanitizeFilename(String original) {
        if (original == null) return null;
        String base = original.replace("\\", "/");
        base = base.substring(base.lastIndexOf('/') + 1);           // enlève le chemin éventuel
        base = base.replaceAll("[\\r\\n\\t]", "");                  // nettoie contrôles
        base = base.replaceAll("[^\\p{L}\\p{N}._-]", "_");          // garde lettres/chiffres/._-
        return base;
    }


    private String escapeHtml(String input) {
        return input == null ? "" : input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }


    private void createSujetNotification(SujetPFE sujet) {
        Notification notif = new Notification();
        notif.setMessage("📄 Nouveau sujet PFE proposé par " + sujet.getPrenom() + " " + sujet.getNom());
        notif.setType("sujet");
        notif.setCreatedAt(new Date());
        notif.setSeen(false);
        notificationRepository.save(notif);
    }

    public Resource loadFileAsResource(String filename) throws MalformedURLException {
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
            if (!Files.exists(filePath)) {
                System.err.println("⚠️ Fichier non trouvé: " + filePath.toAbsolutePath());
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new FileNotFoundException("Fichier introuvable ou illisible : " + filename);
            }
        } catch (Exception e) {
            throw new MalformedURLException("Fichier introuvable ou illisible : " + filename);
        }
    }

    public List<SujetPFE> getSujetsConfirmes() {
        return repo.findByStatut(StatutSujet.CONFIRMEE);
    }

    public List<SujetPFE> getAll() {
        List<SujetPFE> sujets = repo.findAll();

        String baseUrl = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/sujets/files/")
                .toUriString();

        for (SujetPFE sujet : sujets) {
            String fileName = sujet.getFileName();
            if (fileName != null && !fileName.isEmpty()) {
                Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
                if (Files.exists(filePath)) {
                    sujet.setFileUrl(baseUrl + fileName);
                } else {
                    sujet.setFileUrl(null);
                }
            }
        }

        return sujets;
    }

    public Optional<SujetPFE> getById(Long id) {
        return repo.findById(id);
    }

    public SujetPFE update(Long id, SujetPFE updated) {
        return repo.findById(id).map(sujet -> {
            sujet.setNom(updated.getNom());
            sujet.setPrenom(updated.getPrenom());
            sujet.setEmail(updated.getEmail());
            sujet.setDescription(updated.getDescription());
            sujet.setType(updated.getType());
            sujet.setStatut(updated.getStatut());
            sujet.setTitre(updated.getTitre());
            sujet.setPrixEncadrement(updated.getPrixEncadrement());
            sujet.setNombreInscription(updated.getNombreInscription());
            sujet.setProfil(updated.getProfil());
            sujet.setTechnologie(updated.getTechnologie());
            return repo.save(sujet);
        }).orElse(null);
    }

    public void delete(Long id) {
        repo.findById(id).ifPresent(sujet -> {
            if (sujet.getFileName() != null) {
                Path filePath = Paths.get(uploadDir + sujet.getFileName());
                try {
                    Files.deleteIfExists(filePath);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            repo.deleteById(id);
        });
    }

    public SujetsParTypeDTO getSujetsConfirmesGroupes() {
        List<SujetPFE> info = repo.findByStatutAndType(StatutSujet.CONFIRMEE, "Informatique");
        List<SujetPFE> infoIndus = repo.findByStatutAndType(StatutSujet.CONFIRMEE, "Informatique Industrielle");
        return new SujetsParTypeDTO(info, infoIndus);
    }
}

package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.Avis;
import com.example.SMS2I.Entity.Notification;
import com.example.SMS2I.Repository.AvisRepository;
import com.example.SMS2I.Repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
@RequiredArgsConstructor
public class AvisService {

    private final AvisRepository repo;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    // Même logique que CompetenceService : dossier local d'upload
    private final String uploadDir = "uploads/avis/";

    /**
     * Crée un avis avec option d’upload d’image (photo de la personne).
     * - Enregistre le fichier si présent
     * - Stocke le nom du fichier dans Avis.imageName
     * - Envoie un email de confirmation
     * - Crée une notification interne
     */
    public Avis save(Avis avis, MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir + fileName);
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, file.getBytes());
            avis.setImageName(fileName);
        }

        Avis saved = repo.save(avis);

        // ✅ Contenu HTML stylisé (confirmation)
        String emailContent = """
        <html>
          <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
            <div style="max-width: 600px; margin: auto; border: 1px solid #ddd; padding: 20px; border-radius: 8px;">
              <h2 style="color: #007BFF;">Merci pour votre avis ⭐</h2>
              <p>Bonjour <strong>%s %s</strong>,</p>
              <p>Nous avons bien reçu votre avis concernant votre expérience avec <strong>SMS2I</strong>.</p>
              <p>Poste : <strong>%s</strong><br/>Société : <strong>%s</strong></p>
              <blockquote style="margin: 12px 0; padding: 12px 16px; background:#f7f9fc; border-left: 3px solid #0d6efd;">
                %s
              </blockquote>
              <p style="margin-top: 30px;">Cordialement,<br><strong>Groupe SMS2I</strong></p>
            </div>
          </body>
        </html>
        """.formatted(saved.getPrenom(), saved.getNom(), saved.getPoste(), saved.getSociete(), saved.getAvis());

        // ✅ Envoi email (adresse récupérée depuis l’entité)
        if (saved.getEmail() != null && !saved.getEmail().isBlank()) {
            emailService.sendEmail(saved.getEmail(), "✅ Votre avis a bien été reçu - SMS2I", emailContent);
        }

        // ✅ Notification interne
        Notification notif = new Notification();
        notif.setMessage("🗣️ Nouvel avis déposé par " + saved.getPrenom() + " " + saved.getNom() + " (" + saved.getSociete() + ")");
        notif.setType("avis");
        notif.setCreatedAt(new Date());
        notif.setSeen(false);
        notificationRepository.save(notif);

        return saved;
    }

    /**
     * Sert un fichier uploadé sous forme de Resource (pour un GET /files/avis/{filename} par ex.)
     */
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

    /** Récupérer tous les avis */
    public List<Avis> getAll() {
        return repo.findAll();
    }

    /** Récupérer un avis par ID */
    public Optional<Avis> getById(Long id) {
        return repo.findById(id);
    }

    /** Supprimer un avis par ID */
    public void delete(Long id) {
        repo.deleteById(id);
    }

    /**
     * Mettre à jour les champs textuels de l’avis (sans changer l’image).
     * Pour changer l’image, proposer une méthode dédiée ou réutiliser save avec un nouveau fichier.
     */
    public Avis update(Long id, Avis updated) {
        return repo.findById(id).map(a -> {
            a.setNom(updated.getNom());
            a.setPrenom(updated.getPrenom());
            a.setEmail(updated.getEmail());
            a.setPoste(updated.getPoste());
            a.setSociete(updated.getSociete());
            a.setAvis(updated.getAvis());
            // a.setImageName(updated.getImageName()); // si tu veux autoriser la MAJ directe du nom de fichier
            return repo.save(a);
        }).orElse(null);
    }
}

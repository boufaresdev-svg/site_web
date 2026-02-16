package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.Competence;
import com.example.SMS2I.Entity.Notification;
import com.example.SMS2I.Repository.CompetenceRepository;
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
public class CompetenceService {

    private final CompetenceRepository repo;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    private final String uploadDir = "uploads/";

    public Competence save(Competence comp, MultipartFile file) throws IOException {
        if (!file.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir + fileName);
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, file.getBytes());
            comp.setFileName(fileName);
        }

        Competence saved = repo.save(comp);

        // ✅ Contenu HTML stylisé
        String emailContent = """
        <html>
          <body style="font-family: Arial, sans-serif; line-height: 1.6; color: #333;">
            <div style="max-width: 600px; margin: auto; border: 1px solid #ddd; padding: 20px; border-radius: 8px;">
              <h2 style="color: #007BFF;">Fiche de Compétences Reçue ✅</h2>
              <p>Bonjour <strong>%s %s</strong>,</p>
              <p>Nous avons bien reçu votre fiche de compétences.</p>
              <p>Merci pour votre contribution. Notre équipe vous contactera si un besoin correspond à votre profil.</p>
              <p style="margin-top: 30px;">Cordialement,<br><strong>Groupe SMS2I</strong></p>
            </div>
          </body>
        </html>
        """.formatted(saved.getPrenom(), saved.getNom());

        // ✅ Envoi email
        emailService.sendEmail(saved.getEmail(), "📥 Confirmation de réception - Compétence", emailContent);

        // ✅ Notification interne
        Notification notif = new Notification();
        notif.setMessage("🧠 Nouvelle fiche de compétence soumise par " + saved.getPrenom() + " " + saved.getNom());
        notif.setType("competence");
        notif.setCreatedAt(new Date());
        notif.setSeen(false);
        notificationRepository.save(notif);

        return saved;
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



    public List<Competence> getAll() {
        return repo.findAll();
    }

    public Optional<Competence> getById(Long id) {
        return repo.findById(id);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public Competence update(Long id, Competence updated) {
        return repo.findById(id).map(c -> {
            c.setNom(updated.getNom());
            c.setPrenom(updated.getPrenom());
            c.setEmail(updated.getEmail());
            c.setAdresse(updated.getAdresse());
            c.setTelephone(updated.getTelephone());
            c.setSpecialite(updated.getSpecialite());
            c.setCompetence(updated.getCompetence());
            c.setExperience(updated.getExperience());
            return repo.save(c);
        }).orElse(null);
    }


}

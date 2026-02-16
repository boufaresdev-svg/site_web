package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.Notification;
import com.example.SMS2I.Entity.PropositionMaquette;
import com.example.SMS2I.Repository.NotificationRepository;
import com.example.SMS2I.Repository.PropositionMaquetteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
public class PropositionMaquetteService {

    private final PropositionMaquetteRepository repo;
    private final EmailService emailService;
    private final NotificationRepository notificationRepository;

    private final String uploadDir = "uploads/maquettes/";

    @Value("${app.hostname:https://anas-wahada1997.alwaysdata.net}")
    private String hostname;

    public PropositionMaquette save(PropositionMaquette p, MultipartFile file) throws IOException {
        // 📁 Upload fichier (sécurisé)
        if (file != null && !file.isEmpty()) {
            Path uploadPath = Paths.get(uploadDir);                 // ex: "/var/app/uploads/maquettes/"
            Files.createDirectories(uploadPath);

            String original = file.getOriginalFilename();
            String safeOriginal = (original == null) ? "fichier" : original.replaceAll("[\\\\/]+", ""); // évite path traversal
            String fileName = System.currentTimeMillis() + "_" + safeOriginal;

            Path path = uploadPath.resolve(fileName).normalize();
            Files.write(path, file.getBytes());

            p.setFichierNom(fileName);
        }

        PropositionMaquette saved = repo.save(p);

        try {
            String htmlContent = """
            <html>
              <body style="font-family: Arial, sans-serif; background:#f8f9fa; padding:16px;">
                <div style="max-width:620px; margin:auto; background:#ffffff; padding:20px; border:1px solid #e6e6e6; border-radius:8px;">
                  <h2 style="margin-top:0;">Bonjour %s 👋</h2>
                  <p>Nous avons bien reçu votre proposition de maquette.</p>
                  <p>📎 Fichier : <strong>%s</strong></p>
                  <p>Notre équipe va examiner votre soumission prochainement.</p>
                  <hr style="border:none; border-top:1px solid #eee; margin:16px 0;">
                  <p style="margin:0;">Cordialement,<br><strong>Groupe SMS2I</strong></p>
                </div>
              </body>
            </html>
            """.formatted(
                    escapeHtml(saved.getNomPrenom()),
                    escapeHtml(saved.getFichierNom() != null ? saved.getFichierNom() : "Non spécifié")
            );

            // ⚠️ Méthode HTML (Content-Type: text/html; charset=UTF-8)
            emailService.sendEmail(
                    saved.getEmail(),
                    "📐 Proposition de maquette soumise",
                    htmlContent
            );

        } catch (Exception e) {
            System.err.println("Erreur envoi email : " + e.getMessage());
        }

        // ✅ Notification
        try {
            Notification notif = new Notification();
            notif.setMessage("📐 Nouvelle proposition de maquette par " + saved.getNomPrenom());
            notif.setType("maquette");
            notif.setCreatedAt(new Date());
            notif.setSeen(false);
            notificationRepository.save(notif);
        } catch (Exception e) {
            System.err.println("Erreur notification : " + e.getMessage());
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


    public List<PropositionMaquette> findAll() {
        List<PropositionMaquette> list = repo.findAll();
        String baseUrl = hostname + "/api/maquettes/files/";

        for (PropositionMaquette p : list) {
            if (p.getFichierNom() != null && !p.getFichierNom().isEmpty()) {
                p.setFichierUrl(baseUrl + p.getFichierNom());
            }
        }

        return list;
    }

    public Optional<PropositionMaquette> findById(Long id) {
        return repo.findById(id);
    }

    public void deleteById(Long id) {
        repo.findById(id).ifPresent(maquette -> {
            if (maquette.getFichierNom() != null) {
                Path filePath = Paths.get(uploadDir + maquette.getFichierNom());
                try {
                    Files.deleteIfExists(filePath);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            repo.deleteById(id);
        });
    }

    public Resource loadFileAsResource(String filename) throws MalformedURLException {
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new IOException("Fichier non lisible : " + filename);
            }
        } catch (Exception e) {
            throw new MalformedURLException("Fichier introuvable : " + filename);
        }
    }
}

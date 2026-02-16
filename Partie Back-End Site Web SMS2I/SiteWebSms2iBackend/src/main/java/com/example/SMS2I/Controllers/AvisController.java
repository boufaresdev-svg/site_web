package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.Avis;
import com.example.SMS2I.Services.AvisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/avis")
@RequiredArgsConstructor
public class AvisController {

    private final AvisService avisService;

    /**
     * Création d'un avis (multipart/form-data)
     * Champs attendus côté formulaire:
     * - prenom, nom, email, poste, societe, avis (texte)
     * - file (image de la personne) [optionnel]
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> create(
            @RequestParam("prenom") String prenom,
            @RequestParam("nom") String nom,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam("poste") String poste,
            @RequestParam("societe") String societe,
            @RequestParam("avis") String avisTexte,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        try {
            Avis avis = new Avis();
            avis.setPrenom(prenom);
            avis.setNom(nom);
            avis.setEmail(email);
            avis.setPoste(poste);
            avis.setSociete(societe);
            avis.setAvis(avisTexte);

            Avis saved = avisService.save(avis, file);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (Exception ex) {
            ex.printStackTrace(); // ⚠️ tu verras la cause exacte dans les logs Railway
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message", "Erreur lors de la création de l'avis",
                            "cause", ex.getClass().getName(),
                            "error", ex.getMessage()
                    ));
        }
    }
    /** Récupérer tous les avis */
    @GetMapping
    public ResponseEntity<List<Avis>> getAll() {
        return ResponseEntity.ok(avisService.getAll());
    }

    /** Récupérer un avis par id */
    @GetMapping("/{id}")
    public ResponseEntity<Avis> getById(@PathVariable Long id) {
        return avisService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Mettre à jour un avis (JSON)
     * NB: pour mettre à jour l’image, utiliser l’endpoint /{id}/image
     */
    @PutMapping("/{id}")
    public ResponseEntity<Avis> update(@PathVariable Long id, @Valid @RequestBody Avis updated) {
        Avis res = avisService.update(id, updated);
        if (res == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(res);
    }

    /** Supprimer un avis par id */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        avisService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Upload / Remplacement de l'image d'un avis existant
     */
    @PostMapping(path = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Avis> uploadImage(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file
    ) throws Exception {
        Avis updated = avisService.save(
                // on ne change pas les champs texte, donc on passe un "shell" avec seulement l'id
                avisService.getById(id).orElseThrow(() -> new IllegalArgumentException("Avis introuvable: " + id)),
                file
        );
        return ResponseEntity.ok(updated);
    }

    /**
     * Servir un fichier uploadé (image)
     * URL: GET /api/avis/files/{filename}
     * -> renvoie l'image stockée dans "uploads/avis/"
     */
    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) throws MalformedURLException {
        Resource file = avisService.loadFileAsResource(filename);
        // Déduire le Content-Type si possible
        String contentType = "application/octet-stream";
        try {
            Path p = Paths.get("uploads/avis/").resolve(filename).normalize();
            String probe = Files.probeContentType(p);
            if (StringUtils.hasText(probe)) contentType = probe;
        } catch (Exception ignored) {}

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(file);
    }
}

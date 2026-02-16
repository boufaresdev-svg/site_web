package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.PropositionMaquette;
import com.example.SMS2I.Services.PropositionMaquetteService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/maquettes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PropositionMaquetteController {

    private static final Logger log = LoggerFactory.getLogger(PropositionMaquetteController.class);
    private final PropositionMaquetteService service;

    // ✅ POST avec fichier
    @PostMapping
    public ResponseEntity<PropositionMaquette> submitMaquette(
            @RequestPart("maquette") PropositionMaquette maquette,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        try {
            log.info("Réception d'une proposition de maquette : {}", maquette.getEmail());
            PropositionMaquette saved = service.save(maquette, file);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            log.error("Erreur lors de la soumission : {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .header("X-Error", "Erreur serveur : " + e.getMessage())
                    .build();
        }
    }

    // ✅ GET all
    @GetMapping("/all")
    public ResponseEntity<List<PropositionMaquette>> getAll() {
        log.info("Récupération de toutes les propositions de maquette");
        return ResponseEntity.ok(service.findAll());
    }


    // ✅ GET fichier téléchargé
    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename, HttpServletRequest request) throws MalformedURLException {
        log.info("Téléchargement du fichier : {}", filename);
        Resource resource = service.loadFileAsResource(filename);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    // ✅ DELETE by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Suppression de la maquette avec ID : {}", id);
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

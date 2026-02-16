package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.Projet;
import com.example.SMS2I.Services.ProjetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/projets")
public class ProjetController {

    private final ProjetService projetService;

    @PostMapping("/upload")
    public ResponseEntity<Projet> uploadProjetWithImage(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String duree,
            @RequestParam String client,
            @RequestParam String technologie,
            @RequestParam("image") MultipartFile imageFile) throws IOException {

        String filename = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
        Path path = Paths.get("uploads", filename);
        Files.createDirectories(path.getParent());
        Files.copy(imageFile.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

        String imageUrl = "https://anas-wahada1997.alwaysdata.net/images/" + filename;

        Projet projet = projetService.createProjet(title, description, duree, client, imageUrl, technologie);
        return ResponseEntity.status(HttpStatus.CREATED).body(projet);
    }

    @PutMapping("/upload/{id}")
    public ResponseEntity<Projet> updateProjetWithImage(
            @PathVariable Long id,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String duree,
            @RequestParam(required = false) String client,
            @RequestParam(required = false) String technologie,
            @RequestParam(value = "image", required = false) MultipartFile imageFile
    ) throws IOException {

        String imageUrl = null;
        if (imageFile != null && !imageFile.isEmpty()) {
            String filename = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            Path path = Paths.get("uploads", filename);
            Files.createDirectories(path.getParent());
            Files.copy(imageFile.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            imageUrl = "https://anas-wahada1997.alwaysdata.net/images/" + filename;
        }

        return projetService.updateProjet(id, title, description, duree, client, imageUrl, technologie)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/getallprojets")
    public List<Projet> getAll() {
        return projetService.getAllProjet();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        projetService.deleteProjet(id);
    }
}

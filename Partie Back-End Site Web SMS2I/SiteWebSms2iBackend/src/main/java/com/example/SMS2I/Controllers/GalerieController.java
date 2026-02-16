package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.Galerie;
import com.example.SMS2I.Services.GalerieService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/galeries")
public class GalerieController {

    private final GalerieService galerieService;

    public GalerieController(GalerieService galerieService) {
        this.galerieService = galerieService;
    }

    // ✅ POST : Ajouter une galerie
    @PostMapping("/add")
    public ResponseEntity<Galerie> addGalerie(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("client") String client,
            @RequestParam("image") MultipartFile image) throws IOException {

        Galerie saved = galerieService.saveGalerie(title, description, client, image);
        return ResponseEntity.ok(saved);
    }

    // ✅ GET : Récupérer toutes les galeries
    @GetMapping
    public ResponseEntity<List<Galerie>> getAllGaleries() {
        return ResponseEntity.ok(galerieService.getAllGaleries());
    }

    // ✅ GET : Galerie par ID
    @GetMapping("/{id}")
    public ResponseEntity<Galerie> getGalerieById(@PathVariable Long id) {
        Galerie galerie = galerieService.getGalerieById(id);
        return galerie != null ? ResponseEntity.ok(galerie) : ResponseEntity.notFound().build();
    }

    // ✅ PUT : Mettre à jour une galerie (avec ou sans nouvelle image)
    @PutMapping("/update/{id}")
    public ResponseEntity<Galerie> updateGalerie(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("client") String client,
            @RequestParam(value = "image", required = false) MultipartFile image) throws IOException {

        Galerie updated = galerieService.updateGalerie(id, title, description, client, image);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    // ✅ DELETE : Supprimer une galerie
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteGalerie(@PathVariable Long id) {
        boolean deleted = galerieService.deleteGalerie(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}

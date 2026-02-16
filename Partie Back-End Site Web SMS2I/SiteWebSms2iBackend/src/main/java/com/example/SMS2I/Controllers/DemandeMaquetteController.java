package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.DemandeMaquette;
import com.example.SMS2I.Services.DemandeMaquetteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/demandes")
@RequiredArgsConstructor
public class DemandeMaquetteController {

    private final DemandeMaquetteService service;

    @PostMapping
    public ResponseEntity<DemandeMaquette> create(@RequestBody DemandeMaquette demande) {
        return ResponseEntity.ok(service.save(demande));
    }

    // ✅ Obtenir toutes les demandes
    @GetMapping("/getalldemande")
    public ResponseEntity<List<DemandeMaquette>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // ✅ Obtenir une demande par ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body((DemandeMaquette) Map.of("message", "Demande non trouvée")));
    }

    // ✅ Mettre à jour une demande
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody DemandeMaquette updated) {
        return service.findById(id)
                .map(existing -> {
                    existing.setNomComplet(updated.getNomComplet());
                    existing.setEmail(updated.getEmail());
                    existing.setInstitution(updated.getInstitution());
                    existing.setDescriptionBesoin(updated.getDescriptionBesoin());
                    existing.setDateSouhaitee(updated.getDateSouhaitee());
                    return ResponseEntity.ok(service.save(existing));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body((DemandeMaquette) Map.of("message", "Demande à mettre à jour non trouvée")));
    }

    // ✅ Supprimer une demande
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(Map.of("message", "Demande supprimée"));
    }
}

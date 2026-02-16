package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.Formation;
import com.example.SMS2I.Entity.InscriptionFormation;
import com.example.SMS2I.Services.FormationService;
import com.example.SMS2I.Services.InscriptionFormationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inscriptions/formation")
public class InscriptionFormationController {

    private final InscriptionFormationService inscriptionService;
    private final FormationService formationService;

    public InscriptionFormationController(
            InscriptionFormationService inscriptionService,
            FormationService formationService
    ) {
        this.inscriptionService = inscriptionService;
        this.formationService = formationService;
    }

    // 🔁 Récupérer tous les types de formations
    @GetMapping("/types")
    public List<String> getAllFormationTypes() {
        return formationService.getAllTypes();
    }

    // 🔁 Récupérer les formations par type
    @GetMapping("/typeformations")
    public List<Formation> getFormationsByType(@RequestParam String type) {
        System.out.println("Type reçu : " + type);
        return formationService.getByType(type);
    }

    // 🔁 Récupérer toutes les inscriptions
    @GetMapping
    public List<InscriptionFormation> getAllInscriptions() {
        return inscriptionService.findAll();
    }

    // 🔁 Récupérer une inscription par ID
    @GetMapping("/{id}")
    public ResponseEntity<InscriptionFormation> getById(@PathVariable Long id) {
        return inscriptionService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ Créer une nouvelle inscription
    @PostMapping
    public ResponseEntity<InscriptionFormation> create(@RequestBody InscriptionFormation dto) {
        InscriptionFormation saved = inscriptionService.save(dto);
        return ResponseEntity.ok(saved);
    }

    // ✅ Modifier une inscription (mise à jour complète, avec email si état = confirmé)
    @PutMapping("/{id}")
    public ResponseEntity<InscriptionFormation> update(@PathVariable Long id,
                                                       @RequestBody InscriptionFormation dto) {
        return inscriptionService.findById(id)
                .map(existing -> {
                    dto.setId(id); // s'assurer que l'ID reste correct
                    InscriptionFormation updated = inscriptionService.update(id, dto);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ Confirmer manuellement un paiement (admin)
    @PatchMapping("/paiement/confirmer/{id}")
    public ResponseEntity<?> confirmerPaiement(@PathVariable Long id) {
        inscriptionService.confirmerPaiement(id);
        return ResponseEntity.ok("✅ Paiement confirmé avec succès");
    }

    // 🗑 Supprimer une inscription
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (inscriptionService.findById(id).isPresent()) {
            inscriptionService.delete(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

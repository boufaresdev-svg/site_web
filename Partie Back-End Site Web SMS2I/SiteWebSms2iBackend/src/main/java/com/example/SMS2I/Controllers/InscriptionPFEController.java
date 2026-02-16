package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.InscriptionPFE;
import com.example.SMS2I.Services.InscriptionPFEService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inscriptions")
public class InscriptionPFEController {

    private final InscriptionPFEService inscriptionService;

    // ✅ GET ALL
    @GetMapping
    public ResponseEntity<List<InscriptionPFE>> getAllInscriptions() {
        List<InscriptionPFE> inscriptions = inscriptionService.getAllInscriptions();
        return ResponseEntity.ok(inscriptions);
    }

    // ✅ GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getInscriptionById(@PathVariable int id) {
        Optional<InscriptionPFE> inscriptionOpt = inscriptionService.getInscriptionById(id);
        if (inscriptionOpt.isPresent()) {
            return ResponseEntity.ok(inscriptionOpt.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Inscription avec l'ID " + id + " non trouvée.");
        }
    }

    // ✅ CREATE
    @PostMapping("/sujet/{sujetId}")
    public ResponseEntity<?> createInscription(@PathVariable Long sujetId,
                                               @RequestBody InscriptionPFE inscription) {
        Optional<InscriptionPFE> createdOpt = inscriptionService.createInscription(sujetId, inscription);
        if (createdOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOpt.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Sujet avec ID " + sujetId + " introuvable.");
        }
    }

    // ✅ UPDATE (déclenche l'envoi d'e-mail uniquement si l'état est changé vers "PAIEMENT_CONFIRMÉ_AVEC_SUCCÈS")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateInscription(@PathVariable int id,
                                               @RequestBody InscriptionPFE updatedInscription) {
        Optional<InscriptionPFE> updatedOpt = inscriptionService.updateInscription(id, updatedInscription);
        if (updatedOpt.isPresent()) {
            return ResponseEntity.ok(updatedOpt.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Inscription avec l'ID " + id + " non trouvée.");
        }
    }

    // ✅ DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInscription(@PathVariable int id) {
        boolean deleted = inscriptionService.deleteInscription(id);
        if (deleted) {
            return ResponseEntity.ok("Inscription supprimée avec succès.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Inscription avec l'ID " + id + " non trouvée.");
        }
    }
}

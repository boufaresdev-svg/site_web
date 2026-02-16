package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.Formation;
import com.example.SMS2I.Entity.FormationsParTypeDTO;
import com.example.SMS2I.Repository.FormationRepository;
import com.example.SMS2I.Services.FormationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/formations")
public class FormationController {

    private final FormationService service;
    private FormationRepository formationRepository;


    public FormationController(FormationService service) {
        this.service = service;
    }

    // 🔹 Créer une nouvelle formation + envoyer email (admin + utilisateur)
    @PostMapping
    public ResponseEntity<Formation> submitFormationRequest(@RequestBody Formation request) {
        Formation saved = service.saveRequest(request);
        return ResponseEntity.ok(saved);
    }

    // 🔹 Récupérer toutes les formations
    @GetMapping("/getallformation")
    public ResponseEntity<List<Formation>> getAllRequests() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/confirmetype")
    public ResponseEntity<FormationsParTypeDTO> getFormationsConfirmesParType() {
        return ResponseEntity.ok(service.getFormationsConfirmesGroupes());
    }


    // 🔹 Récupérer une formation par ID
    @GetMapping("/{id}")
    public ResponseEntity<Formation> getFormationRequest(@PathVariable Long id) {
        Optional<Formation> optional = service.getById(id);
        return optional.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }




    // 🔹 Modifier une formation
    @PutMapping("/{id}")
    public ResponseEntity<Formation> updateFormationRequest(@PathVariable Long id,
                                                            @RequestBody Formation updatedRequest) {
        return ResponseEntity.ok(service.updateRequest(id, updatedRequest));
    }




    // 🔹 Supprimer une formation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFormationRequest(@PathVariable Long id) {
        service.deleteRequest(id);
        return ResponseEntity.noContent().build();
    }


}

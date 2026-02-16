package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.SujetPFE;
import com.example.SMS2I.Entity.SujetsParTypeDTO;
import com.example.SMS2I.Services.SujetPFEService;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.List;

@RestController
@RequestMapping("/api/sujets")
@RequiredArgsConstructor
public class SujetPFEController {

    private final SujetPFEService service;

    /**
     * Ajouter un nouveau sujet avec fichier
     */
    @PostMapping
    public ResponseEntity<SujetPFE> proposerSujet(
            @RequestPart("sujet") SujetPFE sujet,
            @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
        SujetPFE saved = service.save(sujet, file);
        return ResponseEntity.ok(saved);
    }

    /**
     * Récupérer tous les sujets avec lien de téléchargement
     */
    @GetMapping("/getallpfe")
    public ResponseEntity<List<SujetPFE>> getAll() {
        List<SujetPFE> sujets = service.getAll();
        return ResponseEntity.ok(sujets);
    }

    /**
     * Télécharger un fichier associé à un sujet
     */
    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) throws MalformedURLException {
        Resource file = service.loadFileAsResource(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }

    /**
     * Récupérer les sujets confirmés uniquement
     */
    @GetMapping("/confirme")
    public ResponseEntity<List<SujetPFE>> getSujetsConfirmes() {
        return ResponseEntity.ok(service.getSujetsConfirmes());
    }

    /**
     * Regrouper les sujets confirmés par type
     */
    @GetMapping("/confirmes-groupes")
    public SujetsParTypeDTO getSujetsConfirmesGroupes() {
        return service.getSujetsConfirmesGroupes();
    }

    /**
     * Récupérer un seul sujet par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<SujetPFE> getOne(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    


    /**
     * Modifier un sujet existant
     */
    @PutMapping("/{id}")
    public ResponseEntity<SujetPFE> update(@PathVariable Long id, @RequestBody SujetPFE updated) {
        SujetPFE result = service.update(id, updated);
        return result != null ? ResponseEntity.ok(result) : ResponseEntity.notFound().build();
    }

    /**
     * Supprimer un sujet par ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }
}

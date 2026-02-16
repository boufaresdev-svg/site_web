package com.example.SMS2I.Controllers;

import com.example.SMS2I.Entity.Contact;
import com.example.SMS2I.Repository.ContactRepository;
import com.example.SMS2I.Services.ContactService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor

public class ContactController {

    @Autowired
    private ContactService contactService;

    @Autowired
    private ContactRepository contactRepository;

    // ✅ 1. Ajouter un message + envoyer email
    @PostMapping("/send")
    public ResponseEntity<String> sendMessage(@Valid @RequestBody Contact contact) {
        try {
            contactService.sendContactMessage(contact);
            return ResponseEntity.ok("Message enregistré et envoyé avec succès.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de l'envoi du message.");
        }
    }

    // ✅ 2. Récupérer tous les messages
    @GetMapping("allcontact")
    public ResponseEntity<List<Contact>> getAllContacts() {
        return ResponseEntity.ok(contactRepository.findAll());
    }

    // ✅ 3. Récupérer un message par ID
    @GetMapping("getcontact/{id}")
    public ResponseEntity<Contact> getContactById(@PathVariable Long id) {
        Optional<Contact> contact = contactRepository.findById(id);
        return contact.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ 4. Modifier un message existant
    @PutMapping("modifcontact/{id}")
    public ResponseEntity<String> updateContact(@PathVariable Long id, @Valid @RequestBody Contact updatedContact) {
        Optional<Contact> existing = contactRepository.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Contact contact = existing.get();
        contact.setName(updatedContact.getName());
        contact.setEmail(updatedContact.getEmail());
        contact.setPhone(updatedContact.getPhone());
        contact.setSubject(updatedContact.getSubject());
        contact.setMessage(updatedContact.getMessage());
        contact.setConsent(updatedContact.isConsent());

        contactRepository.save(contact);
        return ResponseEntity.ok("Message mis à jour avec succès.");
    }

    // ✅ 5. Supprimer un message
    @DeleteMapping("deletecontact/{id}")
    public ResponseEntity<String> deleteContact(@PathVariable Long id) {
        if (!contactRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        contactRepository.deleteById(id);
        return ResponseEntity.ok("Message supprimé avec succès.");
    }


}

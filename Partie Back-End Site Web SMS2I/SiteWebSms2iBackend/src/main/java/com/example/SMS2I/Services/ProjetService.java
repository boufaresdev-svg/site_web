package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.Projet;
import com.example.SMS2I.Repository.ProjetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProjetService {

    private final ProjetRepository projetRepository;

    // Créer un projet avec imageUrl
    public Projet createProjet(String title, String description, String duree, String client, String imageUrl, String technologie) {
        Projet projet = new Projet();
        projet.setTitle(title);
        projet.setDescription(description);
        projet.setDuree(duree);
        projet.setClient(client);
        projet.setTechnologie(technologie);
        projet.setImageUrl(imageUrl);
        return projetRepository.save(projet);
    }

    // Récupérer tous les projets
    public List<Projet> getAllProjet() {
        return projetRepository.findAll();
    }

    // Récupérer un projet par ID
    public Optional<Projet> getProjetById(Long id) {
        return projetRepository.findById(id);
    }

    // Mettre à jour un projet (avec ou sans image)
    public Optional<Projet> updateProjet(Long id, String title, String description, String duree, String client, String imageUrl, String technologie) {
        return projetRepository.findById(id).map(projet -> {
            if (title != null) projet.setTitle(title);
            if (description != null) projet.setDescription(description);
            if (duree != null) projet.setDuree(duree);
            if (client != null) projet.setClient(client);
            if (technologie != null) projet.setTechnologie(technologie);
            if (imageUrl != null && !imageUrl.isBlank()) {
                projet.setImageUrl(imageUrl);
            }
            return projetRepository.save(projet);
        });
    }

    // Supprimer un projet
    public boolean deleteProjet(Long id) {
        if (projetRepository.existsById(id)) {
            projetRepository.deleteById(id);
            return true;
        }
        return false;
    }
}

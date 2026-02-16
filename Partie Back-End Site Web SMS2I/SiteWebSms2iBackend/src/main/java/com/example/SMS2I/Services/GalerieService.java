package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.Galerie;
import com.example.SMS2I.Repository.GalerieRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

@Service
public class GalerieService {

    private final GalerieRepository galerieRepository;

    public GalerieService(GalerieRepository galerieRepository) {
        this.galerieRepository = galerieRepository;
    }

    public Galerie saveGalerie(String title, String description, String client, MultipartFile imageFile) throws IOException {
        // Générer un nom unique pour l’image
        String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();

        // Sauvegarde dans le dossier "uploads"
        Path imagePath = Paths.get("uploads", fileName);
        Files.createDirectories(imagePath.getParent());
        Files.copy(imageFile.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);

        // Création de l'URL d'accès à l’image
        String imageUrl = "https://anas-wahada1997.alwaysdata.net/images/" + fileName;

        // Création et sauvegarde de la galerie
        Galerie galerie = new Galerie();
        galerie.setTitle(title);
        galerie.setDescription(description);
        galerie.setClient(client);
        galerie.setImageUrl(imageUrl);

        return galerieRepository.save(galerie);
    }

    public List<Galerie> getAllGaleries() {
        return galerieRepository.findAll();
    }

    public Galerie getGalerieById(Long id) {
        return galerieRepository.findById(id).orElse(null);
    }



    public Galerie updateGalerie(Long id, String title, String description, String client, MultipartFile imageFile) throws IOException {
        return galerieRepository.findById(id).map(galerie -> {
            galerie.setTitle(title);
            galerie.setDescription(description);
            galerie.setClient(client);

            if (imageFile != null && !imageFile.isEmpty()) {
                try {
                    String fileName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
                    Path path = Paths.get("uploads", fileName);
                    Files.createDirectories(path.getParent());
                    Files.copy(imageFile.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
                    String imageUrl = "https://anas-wahada1997.alwaysdata.net/images/" + fileName;
                    galerie.setImageUrl(imageUrl);
                } catch (IOException e) {
                    throw new RuntimeException("Erreur lors de la sauvegarde de l’image", e);
                }
            }

            return galerieRepository.save(galerie);
        }).orElse(null);
    }

    public boolean deleteGalerie(Long id) {
        if (galerieRepository.existsById(id)) {
            galerieRepository.deleteById(id);
            return true;
        }
        return false;
    }

}

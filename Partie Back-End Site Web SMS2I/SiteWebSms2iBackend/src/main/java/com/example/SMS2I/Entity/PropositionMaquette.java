package com.example.SMS2I.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data

@NoArgsConstructor
@AllArgsConstructor
public class PropositionMaquette {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String telephone;
    private String email;

    @Column(length = 2000)
    private String description;

    private String fichierNom;

    @Transient
    private String fichierUrl;

    private LocalDateTime dateSoumission = LocalDateTime.now();

    public String getNomPrenom() {
        return (prenom + " " + nom).trim();
    }
}

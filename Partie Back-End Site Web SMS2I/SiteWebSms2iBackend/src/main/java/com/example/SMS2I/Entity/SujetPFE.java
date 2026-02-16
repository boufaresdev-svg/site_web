package com.example.SMS2I.Entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SujetPFE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String email;
    private String description;
    private String fileName;
    private String type;
    private String titre;
    private String prixEncadrement;
    private Long nombreInscription = 0L;
    private String profil ;
    private String technologie;

    @Enumerated(EnumType.STRING)
    private StatutSujet statut = StatutSujet.EN_ATTENTE;

    @Transient
    private String fileUrl;

}

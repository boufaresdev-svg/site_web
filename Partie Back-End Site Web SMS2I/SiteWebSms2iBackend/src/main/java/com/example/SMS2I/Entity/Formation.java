package com.example.SMS2I.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})

public class Formation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String titre;
    private String duree ;
    private String certificat ;
    private String technologie ;
    private String formateur ;

    private Long nombreInscription = 0L;


    private String formationType;

    private String theme;

    @Column(length = 3000)
    private String description;

    private Double participants;

    @Column(nullable = true)
    private Double proposerPrix;



    @Enumerated(EnumType.STRING)
    private StatutFormation statut = StatutFormation.EN_ATTENTE ;





}

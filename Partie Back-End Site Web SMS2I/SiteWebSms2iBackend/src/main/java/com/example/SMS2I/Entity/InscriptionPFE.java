package com.example.SMS2I.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

public class InscriptionPFE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private String classe;
    private String specialite;

    @Enumerated(EnumType.STRING)
    private PaiementPFE Etat = PaiementPFE.CONTACTEZ_ADMINISTRATION_DE_SMS2I_POUR_EFFECTUER_LE_PAIEMENT ;



    @ManyToOne
    @JoinColumn(name = "sujet_id")
    private SujetPFE sujet;
    private String sujetTitre;



}






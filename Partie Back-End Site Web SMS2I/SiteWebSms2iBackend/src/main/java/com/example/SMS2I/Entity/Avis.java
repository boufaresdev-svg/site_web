package com.example.SMS2I.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class Avis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String nom;

    @NotBlank
    @Size(max = 100)
    private String prenom;

    @NotBlank
    @Size(max = 150)
    private String poste;

    @NotBlank
    @Size(max = 150)
    private String societe;
    
    @NotBlank
    @Size(max = 150)
    private String email;

    @NotBlank
    @Size(max = 5000)
    private String avis;

    @Size(max = 512)
    private String ImageName;


}


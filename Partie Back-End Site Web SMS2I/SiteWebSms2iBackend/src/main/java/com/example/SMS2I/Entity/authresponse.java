package com.example.SMS2I.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class authresponse {
    private String token;
    private Long userId;
    private String role;
    private String nom;
    private String prenom;
    private String email;
}

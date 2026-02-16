package com.example.SMS2I.Entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;

import java.util.ArrayList;
import java.util.Collection;


@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private String organisme;
    private String adresse;
    private String password;
    private String role ;

    @Column(unique = true)
    private String resetToken;


    public <E> User(String email, String s, ArrayList<E> es) {
    }


    public String getFullName() {
        return prenom + " " + nom;
    }






    public Collection<? extends GrantedAuthority> getAuthorities() {
        return java.util.List.of();
    }

}

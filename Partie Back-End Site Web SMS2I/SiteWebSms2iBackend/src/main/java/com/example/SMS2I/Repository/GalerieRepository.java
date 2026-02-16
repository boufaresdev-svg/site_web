package com.example.SMS2I.Repository;

import com.example.SMS2I.Entity.Galerie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface GalerieRepository extends JpaRepository<Galerie, Long> {
}

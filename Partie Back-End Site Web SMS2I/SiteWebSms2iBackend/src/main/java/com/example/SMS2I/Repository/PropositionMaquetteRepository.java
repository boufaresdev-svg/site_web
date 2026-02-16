package com.example.SMS2I.Repository;

import com.example.SMS2I.Entity.PropositionMaquette;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface PropositionMaquetteRepository extends JpaRepository<PropositionMaquette, Long> {

    Optional<PropositionMaquette> findByFichierNom(String fichierNom);

}

package com.example.SMS2I.Repository;

import com.example.SMS2I.Entity.DemandeMaquette;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository

public interface DemandeMaquetteRepository extends JpaRepository<DemandeMaquette, Long> {
}

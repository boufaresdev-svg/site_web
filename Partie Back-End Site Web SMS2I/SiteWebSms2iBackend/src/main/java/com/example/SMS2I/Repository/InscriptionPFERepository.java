package com.example.SMS2I.Repository;

import com.example.SMS2I.Entity.InscriptionPFE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InscriptionPFERepository extends JpaRepository<InscriptionPFE, Integer> {
}

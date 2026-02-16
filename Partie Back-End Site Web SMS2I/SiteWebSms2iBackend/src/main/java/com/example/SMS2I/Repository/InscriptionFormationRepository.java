package com.example.SMS2I.Repository;

import com.example.SMS2I.Entity.InscriptionFormation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface InscriptionFormationRepository extends JpaRepository<InscriptionFormation , Long> {


}

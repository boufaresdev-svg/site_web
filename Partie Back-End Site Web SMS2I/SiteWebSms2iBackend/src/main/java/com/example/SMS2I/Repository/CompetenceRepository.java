package com.example.SMS2I.Repository;

import com.example.SMS2I.Entity.Competence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompetenceRepository extends JpaRepository<Competence, Long> {

    Optional<Competence> findByFileName(String fileName);



}

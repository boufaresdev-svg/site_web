package com.example.SMS2I.Repository;


import com.example.SMS2I.Entity.Formation;
import com.example.SMS2I.Entity.StatutFormation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormationRepository extends JpaRepository<Formation, Long> {

    List<Formation> findByStatut(StatutFormation statut);

    List<Formation> findByStatutAndFormationType(StatutFormation statut, String formationType);

    // 1) Pour remplir le premier dropdown : récupérer les types
    @Query("SELECT DISTINCT f.formationType FROM Formation f")
    List<String> findDistinctTypes();

    // 2) Pour le second dropdown : récupérer les formations d’un type donné
    List<Formation> findByFormationType(@Param("formationType") String formationType);

    List<Formation> findByFormationTypeIgnoreCaseAndStatut(String type, StatutFormation statut);




}

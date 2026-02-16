package com.example.SMS2I.Repository;


import com.example.SMS2I.Entity.StatutSujet;
import com.example.SMS2I.Entity.SujetPFE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SujetPFERepository extends JpaRepository<SujetPFE, Long > {

    List<SujetPFE> findByStatut(StatutSujet statut);

    List<SujetPFE> findByStatutAndType(StatutSujet statut, String type);


    // ➕ pour loadFileAsResource
    Optional<SujetPFE> findByFileName(String fileName);







}

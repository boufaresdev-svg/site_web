package com.example.SMS2I.Entity;

import java.util.List;



public class FormationsParTypeDTO {

    private List<Formation> interEntreprise;
    private List<Formation> intraEntreprise;
    private List<Formation> universitaire;

    public FormationsParTypeDTO(List<Formation> interEntreprise,
                                List<Formation> intraEntreprise,
                                List<Formation> universitaire) {
        this.interEntreprise = interEntreprise;
        this.intraEntreprise = intraEntreprise;
        this.universitaire = universitaire;
    }

    public List<Formation> getInterEntreprise() {
        return interEntreprise;
    }

    public List<Formation> getIntraEntreprise() {
        return intraEntreprise;
    }

    public List<Formation> getUniversitaire() {
        return universitaire;
    }
}

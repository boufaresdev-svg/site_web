package com.example.SMS2I.Entity;

import java.util.List;

public class SujetsParTypeDTO {

    private List<SujetPFE> informatique;
    private List<SujetPFE> informatiqueIndustrielle;

    public SujetsParTypeDTO(List<SujetPFE> informatique, List<SujetPFE> informatiqueIndustrielle) {
        this.informatique = informatique;
        this.informatiqueIndustrielle = informatiqueIndustrielle;
    }

    public List<SujetPFE> getInformatique() {
        return informatique;
    }

    public List<SujetPFE> getInformatiqueIndustrielle() {
        return informatiqueIndustrielle;
    }
}

package com.example.assurance.engine;

import com.example.assurance.model.CropDeclaration;
import com.example.assurance.model.IndemnisationDecision;

import java.time.LocalDate;

public class CropInsuranceEngine {

    private static final double MONTANT_PAR_HECTARE = 50_000.0;
    private static final double BONIFICATION_ARACHIDE = 0.20;
    private static final String TYPE_CULTURE_ARACHIDE = "Arachide";
    private static final double SEUIL_HECTARES_FRANCHISE = 10.0;
    private static final double TAUX_FRANCHISE = 0.10;

    public IndemnisationDecision evaluer(CropDeclaration dossier, LocalDate dateLimiteSemis) {
        if (dossier.semisDate().isAfter(dateLimiteSemis)) {
            return new IndemnisationDecision("REJETE", 0.0);
        }

        double montant = dossier.hectares() * MONTANT_PAR_HECTARE;

        if (TYPE_CULTURE_ARACHIDE.equalsIgnoreCase(dossier.cropType())) {
            montant *= (1 + BONIFICATION_ARACHIDE);
        }

        if (dossier.hectares() > SEUIL_HECTARES_FRANCHISE) {
            montant *= (1 - TAUX_FRANCHISE);
        }

        return new IndemnisationDecision("APPROUVE", montant);
    }
}
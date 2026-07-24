package com.example.assurance.engine;

import com.example.assurance.model.CropDeclaration;
import com.example.assurance.model.IndemnisationDecision;

import java.time.LocalDate;

public class CropInsuranceEngine {

    private static final double MONTANT_PAR_HECTARE = 50_000.0;

    public IndemnisationDecision evaluer(CropDeclaration dossier, LocalDate dateLimiteSemis) {
        double montant = dossier.hectares() * MONTANT_PAR_HECTARE;
        return new IndemnisationDecision("APPROUVE", montant);
    }
}
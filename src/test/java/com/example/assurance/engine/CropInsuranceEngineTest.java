package com.example.assurance.engine;

import com.example.assurance.model.CropDeclaration;
import com.example.assurance.model.IndemnisationDecision;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CropInsuranceEngineTest {

    private final CropInsuranceEngine engine = new CropInsuranceEngine();

    @Test
    void devrait_calculer_indemnisation_de_base_pour_5_hectares() {
        // 5 hectares x 50 000 FCFA = 250 000 FCFA
        CropDeclaration dossier = new CropDeclaration(
                "F001", 5.0, "Mil", LocalDate.of(2026, 6, 1), "ZoneA"
        );
        LocalDate dateLimiteSemis = LocalDate.of(2026, 7, 1);

        IndemnisationDecision decision = engine.evaluer(dossier, dateLimiteSemis);

        assertEquals("APPROUVE", decision.statut());
        assertEquals(250_000.0, decision.montant());
    }

    @Test
    void devrait_appliquer_bonification_20_pourcent_pour_arachide() {
        // 5 hectares x 50 000 = 250 000, puis +20% = 300 000
        CropDeclaration dossier = new CropDeclaration(
                "F002", 5.0, "Arachide", LocalDate.of(2026, 6, 1), "ZoneA"
        );
        LocalDate dateLimiteSemis = LocalDate.of(2026, 7, 1);

        IndemnisationDecision decision = engine.evaluer(dossier, dateLimiteSemis);

        assertEquals("APPROUVE", decision.statut());
        assertEquals(300_000.0, decision.montant());
    }
}
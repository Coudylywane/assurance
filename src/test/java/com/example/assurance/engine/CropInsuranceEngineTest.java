package com.example.assurance.engine;

import com.example.assurance.model.CropDeclaration;
import com.example.assurance.model.IndemnisationDecision;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import com.example.assurance.port.RainfallDataPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class CropInsuranceEngineTest {

    @Mock
    private RainfallDataPort rainfallDataPort;

    private CropInsuranceEngine engine;

    @BeforeEach
    void setUp() {
        engine = new CropInsuranceEngine(rainfallDataPort);
        lenient().when(rainfallDataPort.cumulPluviometrique(org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(100.0); // valeur par défaut sous le seuil, pour ne pas perturber les tests existants
    }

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

    @Test
    void devrait_rejeter_si_semis_apres_date_limite_legale() {
        CropDeclaration dossier = new CropDeclaration(
                "F003", 5.0, "Mil", LocalDate.of(2026, 7, 15), "ZoneA"
        );
        LocalDate dateLimiteSemis = LocalDate.of(2026, 7, 1); // limite dépassée de 14 jours

        IndemnisationDecision decision = engine.evaluer(dossier, dateLimiteSemis);

        assertEquals("REJETE", decision.statut());
        assertEquals(0.0, decision.montant());
    }

    @Test
    void cas_limite_semis_pile_a_la_date_limite() {
        // Semis exactement le jour de la date limite -> ne doit PAS être rejeté sur ce critère
        CropDeclaration dossier = new CropDeclaration(
                "F004", 5.0, "Mil", LocalDate.of(2026, 7, 1), "ZoneA"
        );
        LocalDate dateLimiteSemis = LocalDate.of(2026, 7, 1);

        IndemnisationDecision decision = engine.evaluer(dossier, dateLimiteSemis);

        assertEquals("APPROUVE", decision.statut());
    }
    @Test
    void devrait_appliquer_franchise_10_pourcent_si_plus_de_10_hectares() {
        // 15 hectares x 50 000 = 750 000
        // pas d'arachide, donc pas de bonification
        // franchise 10% : 750 000 x 0.9 = 675 000
        CropDeclaration dossier = new CropDeclaration(
                "F005", 15.0, "Mil", LocalDate.of(2026, 6, 1), "ZoneA"
        );
        LocalDate dateLimiteSemis = LocalDate.of(2026, 7, 1);

        IndemnisationDecision decision = engine.evaluer(dossier, dateLimiteSemis);

        assertEquals("APPROUVE", decision.statut());
        assertEquals(675_000.0, decision.montant());
    }

    @Test
    void devrait_appliquer_franchise_apres_bonification_arachide_si_plus_de_10_hectares() {
        // 12 hectares x 50 000 = 600 000
        // bonification arachide 20% : 600 000 x 1.2 = 720 000
        // franchise 10% (>10 ha) : 720 000 x 0.9 = 648 000
        CropDeclaration dossier = new CropDeclaration(
                "F006", 12.0, "Arachide", LocalDate.of(2026, 6, 1), "ZoneA"
        );
        LocalDate dateLimiteSemis = LocalDate.of(2026, 7, 1);

        IndemnisationDecision decision = engine.evaluer(dossier, dateLimiteSemis);

        assertEquals("APPROUVE", decision.statut());
        assertEquals(648_000.0, decision.montant());
    }

    @Test
    void cas_limite_exactement_10_hectares_pas_de_franchise() {
        // 10 hectares x 50 000 = 500 000, pas de franchise (seuil "plus de 10 hectares" = strictement >)
        CropDeclaration dossier = new CropDeclaration(
                "F007", 10.0, "Mil", LocalDate.of(2026, 6, 1), "ZoneA"
        );
        LocalDate dateLimiteSemis = LocalDate.of(2026, 7, 1);

        IndemnisationDecision decision = engine.evaluer(dossier, dateLimiteSemis);

        assertEquals(500_000.0, decision.montant());
    }
    @Test
    void devrait_rejeter_si_pluviometrie_superieure_a_300mm_meme_si_dossier_parfait() {
        // Dossier par ailleurs parfait : Arachide, 5 hectares, semis dans les temps
        CropDeclaration dossier = new CropDeclaration(
                "F008", 5.0, "Arachide", LocalDate.of(2026, 6, 1), "ZoneB"
        );
        LocalDate dateLimiteSemis = LocalDate.of(2026, 7, 1);
        when(rainfallDataPort.cumulPluviometrique("ZoneB")).thenReturn(350.0);

        IndemnisationDecision decision = engine.evaluer(dossier, dateLimiteSemis);

        assertEquals("REJETE", decision.statut());
        assertEquals(0.0, decision.montant());
    }

    @Test
    void cas_limite_pluviometrie_exactement_300mm_pas_de_rejet_sur_ce_critere() {
        CropDeclaration dossier = new CropDeclaration(
                "F009", 5.0, "Mil", LocalDate.of(2026, 6, 1), "ZoneC"
        );
        LocalDate dateLimiteSemis = LocalDate.of(2026, 7, 1);
        when(rainfallDataPort.cumulPluviometrique("ZoneC")).thenReturn(300.0);

        IndemnisationDecision decision = engine.evaluer(dossier, dateLimiteSemis);

        assertEquals("APPROUVE", decision.statut());
    }
}
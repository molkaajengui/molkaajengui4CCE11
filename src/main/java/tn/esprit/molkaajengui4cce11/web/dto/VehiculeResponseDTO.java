package tn.esprit.molkaajengui4cce11.web.dto;

import java.math.BigDecimal;
import java.util.List;
import tn.esprit.molkaajengui4cce11.domaine.CategorieVehicule;
import tn.esprit.molkaajengui4cce11.domaine.StatutVehicule;

public record VehiculeResponseDTO(
        Long id,
        String immatriculation,
        String marque,
        String modele,
        CategorieVehicule categorie,
        BigDecimal tarifJournalier,
        StatutVehicule statut,
        String agenceNom,
        List<String> equipements
) {
}

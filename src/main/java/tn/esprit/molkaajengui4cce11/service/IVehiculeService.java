package tn.esprit.molkaajengui4cce11.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.molkaajengui4cce11.domaine.CategorieVehicule;
import tn.esprit.molkaajengui4cce11.domaine.StatutVehicule;
import tn.esprit.molkaajengui4cce11.web.dto.NbVehiculesAgenceDTO;
import tn.esprit.molkaajengui4cce11.web.dto.VehiculeRequestDTO;
import tn.esprit.molkaajengui4cce11.web.dto.VehiculeResponseDTO;
import tn.esprit.molkaajengui4cce11.web.dto.VehiculeResumeDTO;

public interface IVehiculeService {

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResumeDTO> findAll();

    VehiculeResponseDTO update(Long id, VehiculeRequestDTO dto);

    void deleteById(Long id);

    VehiculeResponseDTO assignToAgence(Long idVehicule, Long idAgence);

    VehiculeResponseDTO assignEquipementToVehicule(Long idVehicule, Long idEquipement);

    VehiculeResponseDTO desaffecterEquipement(Long idVehicule, Long idEquipement);

    VehiculeResponseDTO desaffecterVehiculeAgence(Long idVehicule);

    // K1 à K10
    List<VehiculeResumeDTO> findByMarque(String marque);

    List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    List<VehiculeResumeDTO> findByTarifBetween(BigDecimal min, BigDecimal max);

    List<VehiculeResumeDTO> findByModeleContaining(String motCle);

    List<VehiculeResumeDTO> findByCategorieIn(List<CategorieVehicule> categories);

    boolean existsByImmatriculation(String immatriculation);

    long countByStatut(StatutVehicule statut);

    List<VehiculeResumeDTO> findTop3MoinsChers();

    List<VehiculeResumeDTO> findByAgenceId(Long agenceId);

    List<VehiculeResumeDTO> findSansAgence();

    // J1 à J8
    List<VehiculeResumeDTO> findByVilleAgence(String ville);

    List<VehiculeResumeDTO> findByEquipement(String libelle);

    List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n);

    List<VehiculeResumeDTO> findReservesParClient(Long clientId);

    List<VehiculeResumeDTO> findJamaisReserves();

    List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date);

    VehiculeResponseDTO findByIdAvecEquipements(Long id);

    List<NbVehiculesAgenceDTO> compterParAgence();
}

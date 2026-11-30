package tn.esprit.molkaajengui4cce11;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.molkaajengui4cce11.Repository.*;
import tn.esprit.molkaajengui4cce11.domaine.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:autoloc_tp_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=true",
        "spring.jpa.properties.hibernate.format_sql=true"
})
class VehiculeTpIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IEquipementRepository equipementRepository;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IMaintenanceRepository maintenanceRepository;

    @Autowired
    private tn.esprit.molkaajengui4cce11.service.IVehiculeService vehiculeService;

    private MockMvc mockMvc;

    private Agence agenceTunis;
    private Agence agenceSfaxVide;
    private Vehicule v1;
    private Vehicule v2;
    private Vehicule v3;
    private Vehicule vSansAgence;
    private Client client1;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        reservationRepository.deleteAll();
        maintenanceRepository.deleteAll();
        vehiculeRepository.deleteAll();
        equipementRepository.deleteAll();
        clientRepository.deleteAll();
        agenceRepository.deleteAll();

        agenceTunis = agenceRepository.save(Agence.builder()
                .nom("Agence Centre Tunis")
                .ville("Tunis")
                .adresse("Av. Habib Bourguiba")
                .telephone("71000001")
                .build());

        agenceSfaxVide = agenceRepository.save(Agence.builder()
                .nom("Agence Sfax Sud")
                .ville("Sfax")
                .adresse("Route de Gabès")
                .telephone("74000002")
                .build());

        Equipement gps = equipementRepository.save(Equipement.builder().libelle("GPS").build());
        Equipement clim = equipementRepository.save(Equipement.builder().libelle("Climatisation").build());
        Equipement bluetooth = equipementRepository.save(Equipement.builder().libelle("Bluetooth").build());

        v1 = Vehicule.builder()
                .immatriculation("120TU1001")
                .marque("Peugeot")
                .modele("208 Active")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(new BigDecimal("95.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .agence(agenceTunis)
                .build();
        v1 = vehiculeRepository.save(v1);
        vehiculeService.assignEquipementToVehicule(v1.getIdVehicule(), gps.getIdEquipement());
        vehiculeService.assignEquipementToVehicule(v1.getIdVehicule(), clim.getIdEquipement());

        v2 = Vehicule.builder()
                .immatriculation("150TU2002")
                .marque("Renault")
                .modele("Clio 5")
                .categorie(CategorieVehicule.CITADINE)
                .tarifJournalier(new BigDecimal("80.00"))
                .statut(StatutVehicule.LOUE)
                .agence(agenceTunis)
                .build();
        v2 = vehiculeRepository.save(v2);
        vehiculeService.assignEquipementToVehicule(v2.getIdVehicule(), gps.getIdEquipement());

        v3 = Vehicule.builder()
                .immatriculation("200TU3003")
                .marque("Peugeot")
                .modele("3008 GT")
                .categorie(CategorieVehicule.SUV)
                .tarifJournalier(new BigDecimal("210.00"))
                .statut(StatutVehicule.MAINTENANCE)
                .agence(agenceTunis)
                .build();
        v3 = vehiculeRepository.save(v3);
        vehiculeService.assignEquipementToVehicule(v3.getIdVehicule(), gps.getIdEquipement());
        vehiculeService.assignEquipementToVehicule(v3.getIdVehicule(), clim.getIdEquipement());
        vehiculeService.assignEquipementToVehicule(v3.getIdVehicule(), bluetooth.getIdEquipement());

        vSansAgence = Vehicule.builder()
                .immatriculation("210TU4004")
                .marque("Dacia")
                .modele("Sandero")
                .categorie(CategorieVehicule.BERLINE)
                .tarifJournalier(new BigDecimal("70.00"))
                .statut(StatutVehicule.DISPONIBLE)
                .build();
        vSansAgence = vehiculeRepository.save(vSansAgence);

        client1 = clientRepository.save(Client.builder()
                .nom("Ben Ali")
                .prenom("Sami")
                .email("sami@esprit.tn")
                .telephone("22000111")
                .numPermis("P12345")
                .dateInscription(LocalDate.of(2026, 1, 10))
                .build());

        reservationRepository.save(Reservation.builder()
                .dateDebut(LocalDate.of(2026, 5, 1))
                .dateFin(LocalDate.of(2026, 5, 5))
                .statut(StatutReservation.CONFIRMEE)
                .vehicule(v2)
                .client(client1)
                .build());

        maintenanceRepository.save(Maintenance.builder()
                .dateDebut(LocalDate.of(2026, 6, 10))
                .dateFin(LocalDate.of(2026, 6, 15))
                .description("Révision générale")
                .vehicule(v3)
                .build());
    }

    @Test
    void etape4_findById_and_findAll_returnExpectedDtosWithoutEntities() throws Exception {
        mockMvc.perform(get("/vehicules/{id}", v1.getIdVehicule()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(v1.getIdVehicule()))
                .andExpect(jsonPath("$.immatriculation").value("120TU1001"))
                .andExpect(jsonPath("$.agenceNom").value("Agence Centre Tunis"))
                .andExpect(jsonPath("$.equipements", containsInAnyOrder("GPS", "Climatisation")))
                .andExpect(jsonPath("$.agence").doesNotExist())
                .andExpect(jsonPath("$.reservations").doesNotExist())
                .andExpect(jsonPath("$.maintenances").doesNotExist());

        mockMvc.perform(get("/vehicules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].immatriculation").exists())
                .andExpect(jsonPath("$[0].agenceNom").doesNotExist())
                .andExpect(jsonPath("$[0].equipements").doesNotExist());
    }

    @Test
    void etape4_and_5_create_and_validation() throws Exception {
        // Création valide -> 201 + agenceNom + DISPONIBLE
        String validJson = """
                {
                  "immatriculation": "220TU5555",
                  "marque": "Toyota",
                  "modele": "Yaris",
                  "categorie": "CITADINE",
                  "tarifJournalier": 110.50,
                  "agenceId": %d
                }
                """.formatted(agenceTunis.getIdAgence());

        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.agenceNom").value("Agence Centre Tunis"))
                .andExpect(jsonPath("$.statut").value("DISPONIBLE"));

        // Agence inexistante -> 404
        String missingAgencyJson = """
                {
                  "immatriculation": "220TU6666",
                  "marque": "Toyota",
                  "modele": "Corolla",
                  "categorie": "BERLINE",
                  "tarifJournalier": 130.00,
                  "agenceId": 999999
                }
                """;
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(missingAgencyJson))
                .andExpect(status().isNotFound());

        // Immatriculation déjà utilisée -> 409
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isConflict());

        // Immatriculation vide -> 400
        String blankPlateJson = """
                {
                  "immatriculation": "",
                  "marque": "Toyota",
                  "modele": "Yaris",
                  "categorie": "CITADINE",
                  "tarifJournalier": 100.00,
                  "agenceId": %d
                }
                """.formatted(agenceTunis.getIdAgence());
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(blankPlateJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.immatriculation").exists());

        // Immatriculation au mauvais format -> 400
        String badPatternJson = """
                {
                  "immatriculation": "ABC-999",
                  "marque": "Toyota",
                  "modele": "Yaris",
                  "categorie": "CITADINE",
                  "tarifJournalier": 100.00,
                  "agenceId": %d
                }
                """.formatted(agenceTunis.getIdAgence());
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badPatternJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.immatriculation").value(containsString("format")));

        // Tarif négatif et catégorie absente -> 400 avec deux erreurs
        String twoErrorsJson = """
                {
                  "immatriculation": "220TU7777",
                  "marque": "Toyota",
                  "modele": "Yaris",
                  "categorie": null,
                  "tarifJournalier": -15.00,
                  "agenceId": %d
                }
                """.formatted(agenceTunis.getIdAgence());
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(twoErrorsJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.tarifJournalier").exists())
                .andExpect(jsonPath("$.categorie").exists());

        // agenceId absent -> 400
        String noAgencyIdJson = """
                {
                  "immatriculation": "220TU8888",
                  "marque": "Toyota",
                  "modele": "Yaris",
                  "categorie": "CITADINE",
                  "tarifJournalier": 100.00,
                  "agenceId": null
                }
                """;
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(noAgencyIdJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.agenceId").exists());
    }

    @Test
    void etape6_keywords_K1_to_K10() throws Exception {
        // K1
        mockMvc.perform(get("/vehicules/recherche/marque/Peugeot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // K2
        mockMvc.perform(get("/vehicules/recherche/categorie/CITADINE/statut/DISPONIBLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].immatriculation").value("120TU1001"));

        // K3 (80.00 puis 95.00)
        mockMvc.perform(get("/vehicules/recherche/tarif/75/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].immatriculation").value("150TU2002"))
                .andExpect(jsonPath("$[1].immatriculation").value("120TU1001"));

        // K4 (case-insensitive)
        mockMvc.perform(get("/vehicules/recherche/modele/clio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].immatriculation").value("150TU2002"));

        // K5
        mockMvc.perform(get("/vehicules/recherche/categories/SUV,BERLINE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // K6
        mockMvc.perform(get("/vehicules/recherche/immatriculation/120TU1001/existe"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // K7
        mockMvc.perform(get("/vehicules/recherche/statut/DISPONIBLE/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("2"));

        // K8 (top 3 moins chers : 70, 80, 95)
        mockMvc.perform(get("/vehicules/recherche/moins-chers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].immatriculation").value("210TU4004"))
                .andExpect(jsonPath("$[1].immatriculation").value("150TU2002"))
                .andExpect(jsonPath("$[2].immatriculation").value("120TU1001"));

        // K9
        mockMvc.perform(get("/vehicules/recherche/agence/{agenceId}", agenceTunis.getIdAgence()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // K10
        mockMvc.perform(get("/vehicules/recherche/sans-agence"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].immatriculation").value("210TU4004"));
    }

    @Test
    void etape7_jointures_J1_to_J8() throws Exception {
        // J1
        mockMvc.perform(get("/vehicules/ville/Tunis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // J2
        mockMvc.perform(get("/vehicules/equipement/Climatisation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // J3 (au moins 2 équipements -> v1 et v3)
        mockMvc.perform(get("/vehicules/equipements/min/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // J4
        mockMvc.perform(get("/vehicules/reserves/client/{clientId}", client1.getIdClient()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].immatriculation").value("150TU2002"));

        // J5
        mockMvc.perform(get("/vehicules/jamais-reserves"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // J6 (2026-06-12 -> v3)
        mockMvc.perform(get("/vehicules/maintenance/2026-06-12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].immatriculation").value("200TU3003"));

        // J7
        mockMvc.perform(get("/vehicules/avec-equipements/{id}", v3.getIdVehicule()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agenceNom").value("Agence Centre Tunis"))
                .andExpect(jsonPath("$.equipements", hasSize(3)));

        // J8
        mockMvc.perform(get("/vehicules/statistiques/par-agence"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[?(@.agenceNom=='Agence Centre Tunis')].nbVehicules", contains(3)))
                .andExpect(jsonPath("$[?(@.agenceNom=='Agence Sfax Sud')].nbVehicules", contains(0)));

        // Swagger / OpenAPI spec
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/vehicules']").exists())
                .andExpect(jsonPath("$.paths['/vehicules/{id}']").exists())
                .andExpect(jsonPath("$.paths['/vehicules/statistiques/par-agence']").exists());
    }
}

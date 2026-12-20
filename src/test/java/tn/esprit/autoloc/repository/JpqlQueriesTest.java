package tn.esprit.autoloc.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.AgenceRevenueDTO;
import tn.esprit.autoloc.dto.ClientReservationCountDTO;

@DataJpaTest
class JpqlQueriesTest {

    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IContratRepository contratRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Test
    void availableVehiclesExcludeOverlappingReservations() {
        LocalDate start = LocalDate.now().plusDays(1);
        LocalDate end = start.plusDays(2);
        Agence agence = createAgency("Tunis");
        Client client = createClient("Sami", "Ben Ali", 1);
        Vehicule reserved = createVehicle(agence, "SUV-1");
        Vehicule free = createVehicle(agence, "SUV-2");
        createReservation(client, reserved, agence, start.plusDays(1), end);

        List<Vehicule> available = vehiculeRepository.findAvailableByCityCategoryAndPeriod(
                "tunis",
                CategorieVehicule.SUV,
                start,
                end,
                StatutVehicule.MAINTENANCE,
                EnumSet.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE)
        );

        assertEquals(List.of(free.getIdVehicule()), available.stream().map(Vehicule::getIdVehicule).toList());
    }

    @Test
    void revenueQueryAggregatesContractAmountsByAgency() {
        Agence agence = createAgency("Sousse");
        Client client = createClient("Amira", "Mansour", 2);
        Vehicule vehicule = createVehicle(agence, "SUV-3");
        Reservation first = createReservation(client, vehicule, agence, LocalDate.now(), LocalDate.now().plusDays(1));
        Reservation second = createReservation(client, vehicule, agence, LocalDate.now().plusDays(2), LocalDate.now().plusDays(3));
        createContract(first, "120.50");
        createContract(second, "79.50");

        List<AgenceRevenueDTO> revenues = contratRepository.calculateRevenueByAgency();

        assertEquals(1, revenues.size());
        assertEquals(agence.getIdAgence(), revenues.get(0).agenceId());
        assertEquals(new BigDecimal("200.00"), revenues.get(0).chiffreAffaires());
    }

    @Test
    void topClientsQueryReturnsAtMostFiveClientsInReservationCountOrder() {
        Agence agence = createAgency("Monastir");
        Vehicule vehicule = createVehicle(agence, "SUV-4");
        Client first = null;
        for (int index = 1; index <= 6; index++) {
            Client client = createClient("Client" + index, "Test", index + 10);
            if (index == 1) {
                first = client;
            }
            for (int count = 0; count <= 6 - index; count++) {
                createReservation(client, vehicule, agence, LocalDate.now(), LocalDate.now().plusDays(1));
            }
        }

        List<ClientReservationCountDTO> topClients =
                clientRepository.findClientsByReservationCount(org.springframework.data.domain.PageRequest.of(0, 5));

        assertEquals(5, topClients.size());
        assertEquals(first.getIdClient(), topClients.get(0).clientId());
        assertEquals(6L, topClients.get(0).nombreReservations());
    }

    private Agence createAgency(String city) {
        Agence agence = new Agence();
        agence.setNom("Agence " + city);
        agence.setVille(city);
        agence.setAdresse("1 rue de test");
        return agenceRepository.save(agence);
    }

    private Client createClient(String firstName, String lastName, int suffix) {
        Client client = new Client();
        client.setNom(lastName);
        client.setPrenom(firstName);
        client.setEmail("client" + suffix + "@example.test");
        client.setNumPermis("PERMIS-" + suffix);
        client.setDateInscription(LocalDate.now());
        return clientRepository.save(client);
    }

    private Vehicule createVehicle(Agence agence, String registration) {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation(registration);
        vehicule.setMarque("Marque");
        vehicule.setModele("Modele");
        vehicule.setCategorie(CategorieVehicule.SUV);
        vehicule.setTarifJournalier(new BigDecimal("100.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setAgence(agence);
        return vehiculeRepository.save(vehicule);
    }

    private Reservation createReservation(
            Client client,
            Vehicule vehicule,
            Agence agence,
            LocalDate start,
            LocalDate end
    ) {
        Reservation reservation = new Reservation();
        reservation.setDateDebut(start);
        reservation.setDateFin(end);
        reservation.setMontantTotal(new BigDecimal("100.00"));
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation.setAgence(agence);
        return reservationRepository.save(reservation);
    }

    private void createContract(Reservation reservation, String amount) {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(LocalDate.now());
        contrat.setMontantTotal(new BigDecimal(amount));
        contrat.setValide(true);
        contrat.setDateDebut(reservation.getDateDebut());
        contrat.setDateFin(reservation.getDateFin());
        contrat.setReservation(reservation);
        contratRepository.save(contrat);
    }
}

package tn.esprit.autoloc.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

@DataJpaTest
class ReservationSchedulerRepositoryTest {

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Test
    void findsEndedActiveReservationsAndDetectsAnotherCurrentRental() {
        LocalDate today = LocalDate.of(2026, 12, 20);
        Client client = createClient();
        Vehicule vehicule = createVehicle();
        Reservation endedReservation = createReservation(client, vehicule, today.minusDays(2), today);
        createReservation(client, vehicule, today, today.plusDays(2));

        List<Reservation> ended = reservationRepository.findByDateFinLessThanEqualAndStatutIn(
                today,
                EnumSet.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE)
        );
        endedReservation.setStatut(StatutReservation.TERMINEE);
        reservationRepository.saveAndFlush(endedReservation);
        boolean anotherRentalIsActive = reservationRepository
                .existsByVehicule_IdVehiculeAndStatutInAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        vehicule.getIdVehicule(),
                        EnumSet.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE),
                        today,
                        today
                );

        assertEquals(List.of(endedReservation.getIdReservation()), ended.stream()
                .map(Reservation::getIdReservation)
                .toList());
        assertTrue(anotherRentalIsActive);
    }

    private Client createClient() {
        Client client = new Client();
        client.setNom("Test");
        client.setPrenom("Client");
        client.setEmail("scheduler@example.test");
        client.setNumPermis("SCHEDULER-1");
        client.setDateInscription(LocalDate.now());
        return clientRepository.save(client);
    }

    private Vehicule createVehicle() {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("SCHEDULER-1");
        vehicule.setMarque("Marque");
        vehicule.setModele("Modele");
        vehicule.setCategorie(CategorieVehicule.SUV);
        vehicule.setTarifJournalier(new BigDecimal("100.00"));
        vehicule.setStatut(StatutVehicule.LOUE);
        return vehiculeRepository.save(vehicule);
    }

    private Reservation createReservation(
            Client client,
            Vehicule vehicule,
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
        return reservationRepository.save(reservation);
    }
}

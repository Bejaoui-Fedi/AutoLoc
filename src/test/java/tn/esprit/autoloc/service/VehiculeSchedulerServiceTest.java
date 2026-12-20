package tn.esprit.autoloc.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@ExtendWith(MockitoExtension.class)
class VehiculeSchedulerServiceTest {

    @Mock
    private IReservationRepository reservationRepository;

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @InjectMocks
    private VehiculeSchedulerService schedulerService;

    @Test
    void completedRentalMarksVehicleAvailableWhenNoOtherRentalIsActive() {
        LocalDate today = LocalDate.of(2026, 12, 20);
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(42L);
        vehicule.setStatut(StatutVehicule.LOUE);
        Reservation reservation = new Reservation();
        reservation.setDateFin(today);
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setVehicule(vehicule);

        when(reservationRepository.findByDateFinLessThanEqualAndStatutIn(eq(today), anySet()))
                .thenReturn(List.of(reservation));
        when(reservationRepository
                .existsByVehicule_IdVehiculeAndStatutInAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        eq(42L), anySet(), eq(today), eq(today)
                ))
                .thenReturn(false);

        schedulerService.closeEndedRentals(today);

        assertEquals(StatutReservation.TERMINEE, reservation.getStatut());
        assertEquals(StatutVehicule.DISPONIBLE, vehicule.getStatut());
        verify(reservationRepository).saveAll(List.of(reservation));
        verify(vehiculeRepository).saveAll(List.of(vehicule));
    }

    @Test
    void vehicleRemainsUnavailableWhenAnotherRentalIsActiveToday() {
        LocalDate today = LocalDate.of(2026, 12, 20);
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(43L);
        vehicule.setStatut(StatutVehicule.LOUE);
        Reservation reservation = new Reservation();
        reservation.setDateFin(today);
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setVehicule(vehicule);

        when(reservationRepository.findByDateFinLessThanEqualAndStatutIn(eq(today), anySet()))
                .thenReturn(List.of(reservation));
        when(reservationRepository
                .existsByVehicule_IdVehiculeAndStatutInAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        eq(43L), anySet(), eq(today), eq(today)
                ))
                .thenReturn(true);

        schedulerService.closeEndedRentals(today);

        assertEquals(StatutReservation.TERMINEE, reservation.getStatut());
        assertEquals(StatutVehicule.LOUE, vehicule.getStatut());
        verify(vehiculeRepository).saveAll(List.of(vehicule));
    }
}

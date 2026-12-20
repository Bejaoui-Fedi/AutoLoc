package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private static final Set<StatutReservation> STATUTS_ACTIFS =
            Set.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE);

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void closeEndedRentals() {
        closeEndedRentals(LocalDate.now());
    }

    void closeEndedRentals(LocalDate today) {
        List<Reservation> endedReservations =
                reservationRepository.findByDateFinLessThanEqualAndStatutIn(today, STATUTS_ACTIFS);
        endedReservations.forEach(reservation -> reservation.setStatut(StatutReservation.TERMINEE));
        reservationRepository.saveAll(endedReservations);

        Map<Long, Vehicule> vehiclesById = new LinkedHashMap<>();
        for (Reservation reservation : endedReservations) {
            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null && vehicule.getIdVehicule() != null) {
                vehiclesById.put(vehicule.getIdVehicule(), vehicule);
            }
        }

        for (Vehicule vehicule : vehiclesById.values()) {
            boolean stillReserved = reservationRepository
                    .existsByVehicule_IdVehiculeAndStatutInAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                            vehicule.getIdVehicule(),
                            STATUTS_ACTIFS,
                            today,
                            today
                    );
            if (!stillReserved) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
            }
        }
        vehiculeRepository.saveAll(List.copyOf(vehiclesById.values()));

        log.info("{} réservation(s) terminée(s) traitée(s)", endedReservations.size());
    }
}

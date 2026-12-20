package tn.esprit.autoloc.service;

import java.util.List;
import java.time.LocalDate;
import tn.esprit.autoloc.domain.Reservation;

public interface IReservationService {
    Reservation create(Reservation reservation);
    Reservation findById(Long id);
    List<Reservation> findAll();
    List<Reservation> findByClientVehicleAndEndDateRange(
            Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin
    );
    Reservation update(Long id, Reservation reservation);
    void deleteById(Long id);
}
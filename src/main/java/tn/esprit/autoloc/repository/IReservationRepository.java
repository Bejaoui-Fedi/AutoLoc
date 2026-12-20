package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Repository
public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    java.util.Optional<Reservation> findFirstByDateDebutAndDateFinOrderByIdReservationDesc(
            LocalDate dateDebut,
            LocalDate dateFin
    );

    List<Reservation> findByDateFinLessThanEqualAndStatutIn(
            LocalDate dateFin,
            Set<StatutReservation> statuts
    );

    boolean existsByVehicule_IdVehiculeAndStatutInAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
            Long vehiculeId,
            Set<StatutReservation> statuts,
            LocalDate dateDebut,
            LocalDate dateFin
    );
}
package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Repository
public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    java.util.Optional<Vehicule> findByImmatriculationIgnoreCase(String immatriculation);

    @EntityGraph(attributePaths = "agence")
    @Query("""
            select distinct v from Vehicule v
            join v.agence a
            where lower(a.ville) = lower(:ville)
              and v.categorie = :categorie
              and v.statut <> :statutMaintenance
              and not exists (
                  select r.idReservation from Reservation r
                  where r.vehicule = v
                    and r.statut in :statutsActifs
                    and r.dateDebut <= :dateFin
                    and r.dateFin >= :dateDebut
              )
            """)
    List<Vehicule> findAvailableByCityCategoryAndPeriod(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("statutMaintenance") StatutVehicule statutMaintenance,
            @Param("statutsActifs") Set<StatutReservation> statutsActifs
    );
}
package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

public interface IVehiculeService {
    Vehicule create(Vehicule vehicule);
    Vehicule findById(Long id);
    List<Vehicule> findAll();
    List<Vehicule> findAvailableByCityCategoryAndPeriod(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin
    );
    Vehicule update(Long id, Vehicule vehicule);
    void deleteById(Long id);
}
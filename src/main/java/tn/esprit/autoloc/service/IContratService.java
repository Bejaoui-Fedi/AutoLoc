package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.AgenceRevenueDTO;

public interface IContratService {
    Contrat create(Contrat contrat);
    Contrat findById(Long id);
    List<Contrat> findAll();
    List<AgenceRevenueDTO> calculateRevenueByAgency();
    List<Contrat> findEndingWithinHours(int hours);
    Contrat update(Long id, Contrat contrat);
    void deleteById(Long id);
}
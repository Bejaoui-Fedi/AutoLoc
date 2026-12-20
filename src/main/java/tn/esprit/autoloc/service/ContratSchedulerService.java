package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratService contratService;

    @Scheduled(cron = "0 0 7 * * *")
    public void logContractsNearExpiry() {
        List<Contrat> contracts = contratService.findEndingWithinHours(48);
        log.info("{} contrat(s) arrivent à échéance dans les prochaines 48 heures", contracts.size());
        contracts.forEach(contrat ->
                log.info("Contrat {} : échéance le {}", contrat.getIdContrat(), contrat.getDateFin())
        );
    }
}

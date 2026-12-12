package com.igniscore.api.scheduler;

import com.igniscore.api.repository.ExpirationRepository;
import com.igniscore.api.service.ExpirationIdentificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpirationScheduler {

    private final ExpirationRepository expirationRepository;
    private final ExpirationIdentificationService identificationService;

    @Scheduled(cron = "${igniscore.expiration.cron:0 0 1 * * *}")
    public void identifyExpirations() {
        log.info("Starting automatic expiration identification");

        var companyIds =
                expirationRepository.findAllCompanyIdsForIdentification();

        for (Integer companyId : companyIds) {
            try {
                identificationService.identifyExpirations(companyId);

                log.info(
                        "Expiration identification completed for company {}",
                        companyId
                );
            } catch (Exception exception) {
                log.error(
                        "Failed to identify expirations for company {}",
                        companyId,
                        exception
                );
            }
        }

        log.info("Automatic expiration identification finished");
    }
}
package com.northwest.seamless.schedulers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.northwest.seamless.entity.appraisal.AppraisalCycle;
import com.northwest.seamless.repository.AppraisalCycleRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AppraisalScheduler {

    private AppraisalCycleRepository appraisalCycleRepository;

    @Scheduled(cron = "0 0 5 * * *", zone = "Africa/Lagos")
    public void endAppraisalCycle() {
        List<AppraisalCycle> appraisalCycles = appraisalCycleRepository.findByIsActiveTrue();

        if (appraisalCycles.isEmpty()) {
            return;
        }

        LocalDate today = LocalDate.now();

        for (AppraisalCycle app : appraisalCycles) {
            if (app.getEndDate() != null &&
                    app.getEndDate().isBefore(today)) {
                app.setActive(false);
            }
        }

        appraisalCycleRepository.saveAll(appraisalCycles);
    }

}

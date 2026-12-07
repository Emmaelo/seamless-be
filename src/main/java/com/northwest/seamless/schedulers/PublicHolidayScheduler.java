package com.northwest.seamless.schedulers;

import java.time.LocalDate;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.northwest.seamless.repository.PublicHolidayRepository;

import lombok.RequiredArgsConstructor;

@Component 
@RequiredArgsConstructor 
public class PublicHolidayScheduler {
    private final PublicHolidayRepository publicHolidayRepository;

     @Scheduled(cron = "0 0 0 * * *", zone = "Africa/Lagos")
    public void removedUsedHolidays(){
        
        LocalDate cutoffDate = LocalDate.now().minusDays(2);

        publicHolidayRepository.deleteByDateLessThanEqual(cutoffDate);
       
    }

}

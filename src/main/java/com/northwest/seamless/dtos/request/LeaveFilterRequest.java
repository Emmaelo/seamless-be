package com.northwest.seamless.dtos.request;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeaveFilterRequest {

    private String leaveName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String year;
    private boolean download;

}

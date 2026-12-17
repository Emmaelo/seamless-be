package com.northwest.seamless.dtos.request;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeaveRequest {
    private String staffId;
    private String leaveName;
    private int duration;
    private LocalDate startDate;
    private String relieverId;
    
}

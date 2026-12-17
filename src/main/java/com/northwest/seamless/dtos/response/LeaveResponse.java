package com.northwest.seamless.dtos.response;

import java.time.LocalDate;

import lombok.Data;

@Data
public class LeaveResponse {
    private int id;
    private String leaveName;
    private int duration;
    private LocalDate startDate;
    private String staffId;
    private Boolean relieverAccepted;
    private Boolean lineManagerApproved;
    private Boolean approved; 
    private String handoverDocumentName;
    private String relieverName;
    private String lineManagerName;
    private String name;
    private LocalDate endDate;

}

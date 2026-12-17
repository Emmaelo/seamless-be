package com.northwest.seamless.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApproveLeaveRequest {
    private String staffId;
    private boolean accept;
    private String name;
    private int id;
    private boolean admin;

}

package com.northwest.seamless.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StaffLeaveDashboard {
    private String leaveName;
    private int daysLeft;
    private boolean eligible;

}

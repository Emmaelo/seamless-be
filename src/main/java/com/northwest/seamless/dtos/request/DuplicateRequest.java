package com.northwest.seamless.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DuplicateRequest {
    private String year;
    private String staffId;
    private String toYear;

}

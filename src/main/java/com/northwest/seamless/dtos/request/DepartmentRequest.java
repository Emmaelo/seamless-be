package com.northwest.seamless.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DepartmentRequest {
    private String staffId; 
    private String department;
    private String identifier;
    private String name;

}

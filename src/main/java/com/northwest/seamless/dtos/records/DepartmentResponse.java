package com.northwest.seamless.dtos.records;

import lombok.Builder;

@Builder 
public record DepartmentResponse(
    String staffId,
    String name
) {

}

package com.northwest.seamless.dtos.records;

import java.time.LocalDate;
import java.util.List;

import lombok.Builder;

@Builder
public record EmployeeProfileExportDto(
        String staffId,
        String fullName,
        String personalEmail,
        String workEmail,
        String phoneNumber,
        String gender,
        LocalDate dateOfBirth,

        String department,
        String jobRole,
        String contractType,
        String location,
        LocalDate dateOfEmployment,
        String managerName,

        String maritalStatus,
        String nationality,
        String stateOfOrigin,
        String residenceAddress,

        String nextOfKinName,
        String nextOfKinPhoneNumber,
        String nextOfKinRelationship,
        String nextOfKinAddress,

        String payGroup,
        String payGrade,
        String grossSalary,

        List<EducationExportDto> education) {

}

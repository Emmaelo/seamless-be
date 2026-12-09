package com.northwest.seamless.dtos.records;

import lombok.Builder;

@Builder 
public record EducationExportDto(
        String universityAttended,
        String degreeObtained,
        String courseOfStudy,
        String yearOfAdmission,
        String yearOfGraduation,
        String gradeObtained) {

}

package com.northwest.seamless.dtos.request;

import org.springframework.web.multipart.MultipartFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EducationRequest {
    private String universityAttended;
    private String degreeObtained;
    private String courseOfStudy;
    private String yearOfGraduation;
    private String yearOfAdmission;
    private String gradeObtained;
    private String certificateKey; 

}

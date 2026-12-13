package com.northwest.seamless.dtos.records;

import java.math.BigDecimal;
import java.util.List;

import com.northwest.seamless.dtos.request.DocumentRequest;
import com.northwest.seamless.dtos.request.EducationRequest;

import lombok.Builder;

@Builder
public record EditableEmployeeRequest(
        String staffId,
        String firstName,
        String lastName,
        String middleName,
        String contractType,
        String phoneNumber,
        String location,
        String department,
        String jobRole,
        boolean confirmed,
        String payGroup,
        String payGrade,
        BigDecimal grossSalary,
        String bankName,
        String accountNumber,
        String bvn,
        String taxIdentificationNumber,
        String pfaAdministrator,
        String rsaNumber,
        String maidenName,
        String maritalStatus,
        String religion,
        String spousePhoneNumber,
        int numberOfChildren,
        String ethnicity,
        String alternatePhoneNumber,
        String alternateEmail,
        String lga,
        String stateOfOrigin,
        String residenceAddress,
        String permanentAddress,
        String nextOfKinName,
        String nextOfKinPhoneNumber,
        String nextOfKinAddress,
        String nextOfKinRelationship,
        List<DocumentRequest> documentRequests,
        List<EducationRequest> educationRecords) {

}

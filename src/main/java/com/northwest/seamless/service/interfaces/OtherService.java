package com.northwest.seamless.service.interfaces;

import java.util.List;

import com.northwest.seamless.dtos.records.EditableEmployeeResponse;
import com.northwest.seamless.dtos.response.ApiResponse;
import com.northwest.seamless.dtos.response.CelebrationResponse;
import com.northwest.seamless.dtos.response.DocumentResponse;
import com.northwest.seamless.dtos.response.EmployeeResponse;
import com.northwest.seamless.entity.hris.Departments;
import com.northwest.seamless.entity.hris.PayGrades;
import com.northwest.seamless.entity.hris.PublicHolidays;


public interface OtherService {
    ApiResponse<List<EmployeeResponse>> findEmployeeDetails(boolean isActive);
    ApiResponse<List<CelebrationResponse>> findCelebrations(String type, String period); 
    ApiResponse<List<Departments>> getDepartments();
    ApiResponse<List<PayGrades>> getPayGrades();
    ApiResponse<List<PublicHolidays>> getPublicHolidays();
    ApiResponse<List<DocumentResponse>> getUserDocuments(String staffId); 
    ApiResponse<EditableEmployeeResponse> getEditableEmployeeResponse(String staffId);
    ApiResponse<List<EmployeeResponse>> findEmployeeInSameDepartment();

   

}

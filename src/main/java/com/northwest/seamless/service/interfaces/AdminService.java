package com.northwest.seamless.service.interfaces;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.northwest.seamless.dtos.records.EditableEmployeeRequest;
import com.northwest.seamless.dtos.request.AppraisalCycleRequest;
import com.northwest.seamless.dtos.request.DepartmentRequest;
import com.northwest.seamless.dtos.request.UserRequest;
import com.northwest.seamless.dtos.response.ApiResponse;

public interface AdminService {
    ApiResponse<String> createEmployee(UserRequest request, Map<String, MultipartFile> files);
    ApiResponse<String> createAppraisalcycle(AppraisalCycleRequest request);
    ApiResponse<String> deleteAppraisalCycle(String year); 
    ApiResponse<String> editAppraisalCycle(String year, LocalDate endDate, String identifier);
    ApiResponse<byte[]> exportAppraisal(int performanceId);
    ApiResponse<String> changeHodOrSupervisor(DepartmentRequest request);
    ApiResponse<String> createDepartment(String department); 
    ApiResponse<String> resetPassword(String staffId);
    ApiResponse<byte[]> exportEmployeeInfo(String staffId);
    ApiResponse<String> sendObjectivesReminder();
    ApiResponse<String> sendSelfAppraisalReminder();
    ApiResponse<String> sendRemindersToSupervisors();
    ApiResponse<byte[]> downloadEmployeeDocuments(int id);
    ApiResponse<String> updateEmployee(EditableEmployeeRequest request, Map<String, MultipartFile> files);

}

package com.northwest.seamless.controllers;

import java.time.LocalDate;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.northwest.seamless.dtos.records.EditableEmployeeRequest;
import com.northwest.seamless.dtos.request.AppraisalCycleRequest;
import com.northwest.seamless.dtos.request.DepartmentRequest;
import com.northwest.seamless.dtos.request.UserRequest;
import com.northwest.seamless.dtos.response.ApiResponse;
import com.northwest.seamless.service.interfaces.AdminService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin")

public class AdminController {

    private final AdminService adminService;

    @PostMapping(value = "/create-employee", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> createEmployee(@RequestPart("employee") UserRequest request,
            @RequestParam(required = false) Map<String, MultipartFile> files) {

        return ResponseEntity.ok().body(adminService.createEmployee(request, files == null ? Map.of() : files));
    }

    @PostMapping("/create-appraisal")
    public ResponseEntity<ApiResponse<String>> createAppraisalCycle(@RequestBody AppraisalCycleRequest request) {

        return ResponseEntity.ok().body(adminService.createAppraisalcycle(request));
    }

    @DeleteMapping("/{year}")
    public ResponseEntity<ApiResponse<String>> deleteAppraisalCycle(@PathVariable String year) {
        return ResponseEntity.ok().body(adminService.deleteAppraisalCycle(year));
    }

    @PatchMapping("/{year}/{endDate}/{identifier}")
    public ResponseEntity<ApiResponse<String>> editAppraisalCycle(@PathVariable String year,
            @PathVariable LocalDate endDate, @PathVariable String identifier) {
        return ResponseEntity.ok().body(adminService.editAppraisalCycle(year, endDate, identifier));

    }

    @GetMapping("/export/{performanceId}")
    public ResponseEntity<ApiResponse<byte[]>> exportAppraisal(@PathVariable int performanceId) {

        ApiResponse<byte[]> response = adminService.exportAppraisal(performanceId);

        return ResponseEntity.ok(response);

    }

    @PutMapping("/update-department")
    public ResponseEntity<ApiResponse<String>> changeHodOrSupervisor(@RequestBody DepartmentRequest request) {
        return ResponseEntity.ok().body(adminService.changeHodOrSupervisor(request));
    }

    @PostMapping("/create-department/{department}")
    public ResponseEntity<ApiResponse<String>> createDepartment(@PathVariable String department) {
        return ResponseEntity.ok().body(adminService.createDepartment(department));

    }

    @PutMapping("/reset-password/{staffId}")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @PathVariable String staffId) {
        return ResponseEntity.ok(adminService.resetPassword(staffId));
    }

    @GetMapping("/export/employee/{staffId}")
    public ResponseEntity<ApiResponse<byte[]>> exportEmployeeInfo(@PathVariable String staffId) {
        ApiResponse<byte[]> response = adminService.exportEmployeeInfo(staffId);
        return ResponseEntity.ok(response);

    }

    @PostMapping("/submission-reminder")
    public ResponseEntity<ApiResponse<String>> sendObjectivesReminder() {
        return ResponseEntity.ok().body(adminService.sendObjectivesReminder());

    }

    @PostMapping("/self-appraisal-reminder")
    public ResponseEntity<ApiResponse<String>> sendSelfAppraisalReminder() {
        return ResponseEntity.ok().body(adminService.sendSelfAppraisalReminder());
    }

    @PostMapping("/supervisor-reminder")
    public ResponseEntity<ApiResponse<String>> sendRemindersToSupervisors() {
        return ResponseEntity.ok().body(adminService.sendRemindersToSupervisors());
    }

    @GetMapping("/download-document")
    public ResponseEntity<ApiResponse<byte[]>> downloadEmployeeDocument(
            @RequestParam int id) {

        return ResponseEntity.ok().body(adminService.downloadEmployeeDocuments(id));
    }

    @PostMapping(value = "/update-employee", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> updateEmployee(@RequestPart("employee") EditableEmployeeRequest request,
            @RequestParam(required = false) Map<String, MultipartFile> files) {
        return ResponseEntity.ok().body(adminService.updateEmployee(request, files == null ? Map.of() : files));

    }

}

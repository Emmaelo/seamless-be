package com.northwest.seamless.controllers;

import java.io.IOException;
import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.northwest.seamless.dtos.request.ApproveLeaveRequest;
import com.northwest.seamless.dtos.request.LeaveRequest;
import com.northwest.seamless.dtos.request.LeaveFilterRequest;
import com.northwest.seamless.dtos.response.ApiResponse;
import com.northwest.seamless.dtos.response.LeaveResponse;
import com.northwest.seamless.dtos.response.StaffLeaveDashboard;
import com.northwest.seamless.service.interfaces.LeaveService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/leave")
public class LeaveController {
    private final LeaveService leaveService;

    @PostMapping(value = "/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<String>> applyForLeave(@RequestPart LeaveRequest request,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        return ResponseEntity.ok().body(leaveService.applyForLeave(request, file));

    }

    @PostMapping("/approve")
    public ResponseEntity<ApiResponse<String>> acceptOrApproveLeave(@RequestBody ApproveLeaveRequest request) {

        return ResponseEntity.ok().body(leaveService.acceptOrApproveLeave(request));

    }

    @GetMapping("/get-notice")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getNoticesForReliever(@RequestParam String staffId) {
        return ResponseEntity.ok().body(leaveService.getNoticesForReliever(staffId));
    }

    @GetMapping("/get-supervisor-notice")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getNoticesForLineManagers(@RequestParam String staffId) {
        return ResponseEntity.ok().body(leaveService.getNoticesForLineManagers(staffId));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<List<StaffLeaveDashboard>>> getLeaveDashboard(String staffId) {
        return ResponseEntity.ok().body(leaveService.getLeaveDashboard(staffId));
    }

    @GetMapping("/handover/{id}")
    public ResponseEntity<ApiResponse<byte[]>> getHandoverDocument(@PathVariable int id) {
        return ResponseEntity.ok(leaveService.getHandoverDocument(id));
    }

    @PostMapping("/rescind/{id}")
    public ResponseEntity<ApiResponse<String>> rescindLeaverequest(@PathVariable int id) {
        return ResponseEntity.ok().body(leaveService.rescindLeaverequest(id));

    }

    @PostMapping("/get-admin-notice")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getNoticesForAdmin(
            @RequestBody LeaveFilterRequest request) {
        return ResponseEntity.ok().body(leaveService.getNoticesForAdmin(request));

    }

    @PostMapping(value = "/download-leave-report", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> downloadLeaveReport(
            @RequestBody LeaveFilterRequest request) throws IOException {

        byte[] file = leaveService.downloadLeaveReport(request);

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("leave-report.xlsx")
                        .build());

        headers.setContentLength(file.length);

        return new ResponseEntity<>(file, headers, HttpStatus.OK);
    }

}

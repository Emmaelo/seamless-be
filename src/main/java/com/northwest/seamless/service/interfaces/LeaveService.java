package com.northwest.seamless.service.interfaces;

import java.io.IOException;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import com.northwest.seamless.dtos.request.ApproveLeaveRequest;
import com.northwest.seamless.dtos.request.LeaveRequest;
import com.northwest.seamless.dtos.request.LeaveFilterRequest;
import com.northwest.seamless.dtos.response.ApiResponse;
import com.northwest.seamless.dtos.response.LeaveResponse;
import com.northwest.seamless.dtos.response.StaffLeaveDashboard;


public interface LeaveService {
    ApiResponse<String> applyForLeave(LeaveRequest request, MultipartFile file);
    ApiResponse<String> acceptOrApproveLeave(ApproveLeaveRequest request);
    ApiResponse<List<LeaveResponse>> getNoticesForReliever(String staffId);
    ApiResponse<List<LeaveResponse>> getNoticesForLineManagers(String staffId);
    ApiResponse<List<StaffLeaveDashboard>> getLeaveDashboard(String staffId);
    ApiResponse<byte[]> getHandoverDocument(int id);
    ApiResponse<String> rescindLeaverequest(int id);
    ApiResponse<List<LeaveResponse>> getNoticesForAdmin(LeaveFilterRequest request);
    byte[] downloadLeaveReport(LeaveFilterRequest request) throws IOException;

}

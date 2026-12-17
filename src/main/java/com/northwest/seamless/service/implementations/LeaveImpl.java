package com.northwest.seamless.service.implementations;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.northwest.seamless.dtos.request.ApproveLeaveRequest;
import com.northwest.seamless.dtos.request.LeaveRequest;
import com.northwest.seamless.dtos.request.LeaveFilterRequest;
import com.northwest.seamless.dtos.response.ApiResponse;
import com.northwest.seamless.dtos.response.LeaveResponse;
import com.northwest.seamless.dtos.response.StaffLeaveDashboard;
import com.northwest.seamless.entity.hris.Departments;
import com.northwest.seamless.entity.hris.EmployeeEntity;
import com.northwest.seamless.entity.leave.LeaveEntity;
import com.northwest.seamless.repository.DepartmentRepository;
import com.northwest.seamless.repository.EmployeeEntityRepository;
import com.northwest.seamless.repository.LeaveEntityRepository;
import com.northwest.seamless.service.interfaces.LeaveService;
import com.northwest.seamless.utils.LeaveSpecification;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LeaveImpl implements LeaveService {
    private final LeaveEntityRepository leaveEntityRepository;
    private final EmployeeEntityRepository employeeEntityRepository;
    private final DepartmentRepository departmentRepository;
    private final ModelMapper mapper;
    private final GraphMailService graphMailService;

    // for staffs
    public ApiResponse<String> applyForLeave(LeaveRequest request, MultipartFile file) {

        String year = String.valueOf(LocalDate.now().getYear());

        LeaveEntity leaveEntity = leaveEntityRepository
                .findByStaffIdAndYearAndLeaveNameAndApprovedTrue(request.getStaffId(), year,
                        request.getLeaveName().toUpperCase())
                .orElse(null);

        if (leaveEntity != null) {
            return ApiResponse.error("Leave already taken");
        }

        EmployeeEntity employee = employeeEntityRepository.findByStaffId(request.getStaffId()).orElse(null);
        if (employee == null) {
            return ApiResponse.error("Employee not found");
        }

        if (!employee.isConfirmed()) {
            return ApiResponse.error("You cannot apply for leave until confirmed");
        }

        if (employee.getStaffId().equals(request.getRelieverId())) {
            return ApiResponse.error("You cannot relieve yourself");
        }

        Departments department = departmentRepository.findByDepartment(employee.getDepartment().toUpperCase())
                .orElse(null);

        if (department == null) {
            return ApiResponse.error("Staff Department not found");
        }

        LeaveEntity newLeaveEntity = LeaveEntity.builder()
                .staffId(request.getStaffId())
                .leaveName(request.getLeaveName())
                .duration(request.getDuration())
                .startDate(request.getStartDate())
                .relieverId(request.getRelieverId())
                .lineManagerId(department.getLineManagerStaffId())
                .name(employee.getFirstName() + " " + employee.getLastName())
                .year(year)
                .build();

        if (file != null && !file.isEmpty()) {

            String contentType = file.getContentType();

            if (contentType == null ||
                    !(contentType.equals("application/pdf") ||
                            contentType.equals("application/msword") ||
                            contentType.equals(
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))) {

                return ApiResponse.error("Only PDF and Word documents are allowed");
            }

            try {
                newLeaveEntity.setHandover(file.getBytes());
                newLeaveEntity.setHandoverDocumentName(file.getOriginalFilename());
                newLeaveEntity.setContentType(contentType);

            } catch (IOException e) {
                return ApiResponse.error("Unable to process handover document");
            }
        }

        leaveEntityRepository.save(newLeaveEntity);

        return ApiResponse.success("Leave request sent for approval");

    }

    // for line managers , relivers and Hr
    public ApiResponse<String> acceptOrApproveLeave(ApproveLeaveRequest request) {

        LeaveEntity leaveEntity = leaveEntityRepository.findById(request.getId())
                .orElse(null);

        if (leaveEntity == null) {
            return ApiResponse.error("Leave Id not found");
        }

        if (request.isAdmin()) {

            if (leaveEntity.getApproved() != null) {
                return ApiResponse.error("Action already taken");
            }
            leaveEntity.setApproved(request.isAccept());
            
            if (request.isAccept()) {
                leaveEntity.setEndDate(calculateDate(leaveEntity.getStartDate(), leaveEntity.getDuration()));
            }

        } else {

            if (leaveEntity.getRelieverId().equals(request.getStaffId())) {

                if (leaveEntity.getRelieverAccepted() != null) {
                    return ApiResponse.error("Action already taken");
                }

                leaveEntity.setRelieverName(request.getName());
                leaveEntity.setRelieverAccepted(request.isAccept());

            } else if (leaveEntity.getLineManagerId().equals(request.getStaffId())) {

                if (leaveEntity.getLineManagerApproved() != null) {
                    return ApiResponse.error("Action already taken");
                }
                leaveEntity.setLineManagerName(request.getName());
                leaveEntity.setLineManagerApproved(request.isAccept());

            }

        }

        leaveEntityRepository.save(leaveEntity);

        String action = request.isAccept() ? "approved" : "rejected";

        return ApiResponse.success("Leave " + action);

    }

    private LocalDate calculateDate(LocalDate startDate, int duration) {

        LocalDate endDate = startDate;
        int daysAdded = 0;

        while (daysAdded < duration) {

            if (endDate.getDayOfWeek() != DayOfWeek.SATURDAY &&
                    endDate.getDayOfWeek() != DayOfWeek.SUNDAY) {

                daysAdded++;
            }

            if (daysAdded < duration) {
                endDate = endDate.plusDays(1);
            }
        }

        return endDate;
    }

    // for relievers and Self

    public ApiResponse<List<LeaveResponse>> getNoticesForReliever(String staffId) {

        String year = String.valueOf(LocalDate.now().getYear());

        List<LeaveResponse> responses = new ArrayList<>();

        List<LeaveEntity> leaveEntities = leaveEntityRepository.findLeavesByRelieverId(staffId, year);

        List<LeaveEntity> myAppliedLeave = leaveEntityRepository.findByStaffIdAndYear(staffId, year);

        if (!leaveEntities.isEmpty()) {

            for (LeaveEntity lv : leaveEntities) {
                responses.add(mapper.map(lv, LeaveResponse.class));
            }

        }

        if (!myAppliedLeave.isEmpty()) {
            for (LeaveEntity mlv : myAppliedLeave) {
                responses.add(mapper.map(mlv, LeaveResponse.class));
            }

        }

        return ApiResponse.success("success", responses);
    }

    // For Supervisors
    public ApiResponse<List<LeaveResponse>> getNoticesForLineManagers(String staffId) {

        String year = String.valueOf(LocalDate.now().getYear());

        List<LeaveResponse> responses = new ArrayList<>();

        List<LeaveEntity> leaveEntities = leaveEntityRepository.findLeavesByLineManagerId(staffId, year);

        if (!leaveEntities.isEmpty()) {

            for (LeaveEntity lv : leaveEntities) {
                responses.add(mapper.map(lv, LeaveResponse.class));
            }

        }
        return ApiResponse.success("success", responses);
    }

    public ApiResponse<List<StaffLeaveDashboard>> getLeaveDashboard(String staffId) {

        String year = String.valueOf(LocalDate.now().getYear());

        LocalDate today = LocalDate.now();

        List<LeaveEntity> leaveEntities = leaveEntityRepository.findByStaffIdAndYear(staffId, year);

        // Define the three leave types and their maximum days
        Map<String, Integer> leaveTypes = new LinkedHashMap<>();

        leaveTypes.put("Annual", 10);
        leaveTypes.put("Compassionate", 5);
        leaveTypes.put("Sick", 3);

        List<StaffLeaveDashboard> dashboard = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : leaveTypes.entrySet()) {

            String leaveName = entry.getKey();
            int maximumDays = entry.getValue();

            // Get all records belonging to this leave type
            List<LeaveEntity> matchingLeaves = leaveEntities.stream()
                    .filter(l -> l.getLeaveName() != null &&
                            l.getLeaveName().equalsIgnoreCase(leaveName))
                    .collect(Collectors.toList());

            // No application exists
            if (matchingLeaves.isEmpty()) {

                dashboard.add(StaffLeaveDashboard.builder()
                        .leaveName(leaveName)
                        .daysLeft(maximumDays)
                        .eligible(true)
                        .build());

                continue;
            }

            // Check if any application has been approved
            Optional<LeaveEntity> approvedLeave = matchingLeaves.stream()
                    .filter(l -> Boolean.TRUE.equals(l.getApproved()))
                    .findFirst();

            if (approvedLeave.isPresent()) {

                LeaveEntity leave = approvedLeave.get();

                int daysLeft = 0;

                if (leave.getStartDate() != null &&
                        leave.getEndDate() != null &&
                        !today.isBefore(leave.getStartDate()) &&
                        !today.isAfter(leave.getEndDate())) {

                    daysLeft = countWorkingDays(today, leave.getEndDate());
                }

                dashboard.add(StaffLeaveDashboard.builder()
                        .leaveName(leaveName)
                        .daysLeft(daysLeft)
                        .eligible(false)
                        .build());

                continue;
            }

            // Check if any application is pending (approved = null)
            boolean hasPending = matchingLeaves.stream()
                    .anyMatch(l -> l.getApproved() == null);

            if (hasPending) {

                dashboard.add(StaffLeaveDashboard.builder()
                        .leaveName(leaveName)
                        .daysLeft(maximumDays)
                        .eligible(false)
                        .build());

                continue;
            }

            // All existing applications were rejected (approved = false)
            dashboard.add(StaffLeaveDashboard.builder()
                    .leaveName(leaveName)
                    .daysLeft(maximumDays)
                    .eligible(true)
                    .build());
        }

        return ApiResponse.success("success", dashboard);
    }

    private int countWorkingDays(LocalDate startDate, LocalDate endDate) {

        int count = 0;

        LocalDate date = startDate;

        while (!date.isAfter(endDate)) {

            if (date.getDayOfWeek() != DayOfWeek.SATURDAY &&
                    date.getDayOfWeek() != DayOfWeek.SUNDAY) {

                count++;
            }

            date = date.plusDays(1);
        }

        return count;
    }

    public ApiResponse<String> rescindLeaverequest(int id) {
        LeaveEntity leaveEntity = leaveEntityRepository.findById(id).orElse(null);

        if (leaveEntity == null) {
            return ApiResponse.error("Leave not found");
        }

        if (leaveEntity.getApproved() == null) {

            leaveEntityRepository.delete(leaveEntity);
            return ApiResponse.success("Leave rescinded");
        }

        return ApiResponse.error("leave cannot be rescinded");
    }

    public ApiResponse<byte[]> getHandoverDocument(int id) {

        LeaveEntity leaveEntity = leaveEntityRepository.findById(id).orElse(null);

        if (leaveEntity == null) {
            return ApiResponse.error("Leave not found");
        }

        if (leaveEntity.getHandover() == null ||
                leaveEntity.getHandover().length == 0) {
            return ApiResponse.error("Handover document not found");
        }

        return ApiResponse.success("success", leaveEntity.getHandover());
    }

    public ApiResponse<List<LeaveResponse>> getNoticesForAdmin(LeaveFilterRequest request) {

        List<LeaveEntity> allLeave = leaveEntityRepository.findAll(LeaveSpecification.filter(request));

        List<LeaveResponse> leaveResponses = new ArrayList<>();

        for (LeaveEntity lv : allLeave) {
            leaveResponses.add(mapper.map(lv, LeaveResponse.class));
        }

        return ApiResponse.success("success", leaveResponses);
    }

    public byte[] downloadLeaveReport(LeaveFilterRequest request) throws IOException {

        // Reuse the existing filtering method.
        ApiResponse<List<LeaveResponse>> response = getNoticesForAdmin(request);

        if (response == null || !response.isSuccessful()
                || response.getResponseBody() == null) {
            throw new RuntimeException("Unable to retrieve leave records for download");
        }

        List<LeaveResponse> leaves = response.getResponseBody();

        try (Workbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Leave Report");

            // Header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(
                    IndexedColors.LIGHT_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Header row
            Row header = sheet.createRow(0);

            String[] columns = {
                    "Leave Name",
                    "Staff Name",
                    "Staff ID",
                    "Start Date",
                    "End Date"
            };

            for (int i = 0; i < columns.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            int rowNumber = 1;

            for (LeaveResponse leave : leaves) {
                Row row = sheet.createRow(rowNumber++);

                row.createCell(0).setCellValue(
                        leave.getLeaveName() != null ? leave.getLeaveName() : "");

                row.createCell(1).setCellValue(
                        leave.getName() != null ? leave.getName() : "");

                row.createCell(2).setCellValue(
                        leave.getStaffId() != null ? leave.getStaffId() : "");

                row.createCell(3).setCellValue(
                        leave.getStartDate() != null
                                ? leave.getStartDate().toString()
                                : "");

                row.createCell(4).setCellValue(
                        leave.getEndDate() != null
                                ? leave.getEndDate().toString()
                                : "");
            }

            // Automatically adjust column widths
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);

            return outputStream.toByteArray();
        }
    }

}

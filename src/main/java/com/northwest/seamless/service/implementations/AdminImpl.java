package com.northwest.seamless.service.implementations;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.northwest.seamless.dtos.records.AppraisalExportDto;
import com.northwest.seamless.dtos.records.BehaviourExportDto;
import com.northwest.seamless.dtos.records.DepartmentResponse;
import com.northwest.seamless.dtos.records.EditableEmployeeRequest;
import com.northwest.seamless.dtos.records.EducationExportDto;
import com.northwest.seamless.dtos.records.EmployeeProfileExportDto;
import com.northwest.seamless.dtos.records.ObjectiveExportDto;
import com.northwest.seamless.dtos.request.AppraisalCycleRequest;
import com.northwest.seamless.dtos.request.DepartmentRequest;
import com.northwest.seamless.dtos.request.DocumentRequest;
import com.northwest.seamless.dtos.request.UserRequest;
import com.northwest.seamless.dtos.response.ApiResponse;
import com.northwest.seamless.entity.appraisal.AppraisalCycle;
import com.northwest.seamless.entity.appraisal.BehaviouralAssessment;
import com.northwest.seamless.entity.appraisal.Objectives;
import com.northwest.seamless.entity.appraisal.PerformanceReview;
import com.northwest.seamless.entity.hris.KYSEntity;
import com.northwest.seamless.entity.hris.SalaryEntity;
import com.northwest.seamless.entity.hris.StaffEducation;
import com.northwest.seamless.entity.hris.Departments;
import com.northwest.seamless.entity.hris.Documents;
import com.northwest.seamless.entity.hris.EmployeeEntity;
import com.northwest.seamless.enumeration.AccessRoles;
import com.northwest.seamless.enumeration.ReviewStatus;
import com.northwest.seamless.exceptions.ApplicationException;
import com.northwest.seamless.repository.AppraisalCycleRepository;
import com.northwest.seamless.repository.DepartmentRepository;
import com.northwest.seamless.repository.DocumentRepository;
import com.northwest.seamless.repository.EmployeeEntityRepository;
import com.northwest.seamless.repository.PerformanceReviewRepository;
import com.northwest.seamless.service.interfaces.AdminService;
import com.northwest.seamless.utils.EmployeeProfileReport;
import com.northwest.seamless.utils.ExportReport;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminImpl implements AdminService {
        private final EmployeeEntityRepository employeeRepository;
        private final AppraisalCycleRepository appraisalCycleRepository;
        private final PasswordEncoder encoder;
        private final PerformanceReviewRepository performanceReviewRepository;
        private final DepartmentRepository departmentRepository;
        private final ExportReport exportReport;
        private final EmployeeProfileReport employeeProfileReport;
        private final GraphMailService graphMailService;
        private final DocumentRepository documentRepository;

        @Transactional
        public ApiResponse<String> createEmployee(UserRequest request, Map<String, MultipartFile> files) {

                if (employeeRepository.existsByWorkEmailOrPersonalEmail(request.getWorkEmail(),
                                request.getPersonalEmail())) {
                        return ApiResponse.error("Company email or Personal email already exists");
                }
                List<Documents> listOfDocuments = new ArrayList<>();

                KYSEntity kys = KYSEntity.builder()
                                .staffId(request.getStaffId())
                                .maidenName(request.getMaidenName())
                                .maritalStatus(request.getMaritalStatus())
                                .religion(request.getReligion())
                                .genotype(request.getGenotype())
                                .bloodGroup(request.getBloodGroup())
                                .placeOfBirth(request.getPlaceOfBirth())
                                .spousePhoneNumber(request.getSpousePhoneNumber())
                                .numberOfChildren(request.getNumberOfChildren())
                                .ethnicity(request.getEthnicity())
                                .alternatePhoneNumber(request.getAlternatePhoneNumber())
                                .alternateEmail(request.getAlternateEmail())
                                .lga(request.getLga())
                                .stateOfOrigin(request.getStateOfOrigin())
                                .nationality(request.getNationality())
                                .residenceAddress(request.getResidenceAddress())
                                .permanentAddress(request.getPermanentAddress())
                                .nextOfKinName(request.getNextOfKinName())
                                .nextOfKinPhoneNumber(request.getNextOfKinPhoneNumber())
                                .nextOfKinAddress(request.getNextOfKinAddress())
                                .nextOfKinRelationship(request.getNextOfKinRelationship())
                                .build();

                if (request.getEducationRecords() != null) {
                        request.getEducationRecords().forEach(educationRequest -> {

                                StaffEducation.StaffEducationBuilder educationBuilder = StaffEducation.builder()
                                                .staffId(request.getStaffId())
                                                .universityAttended(educationRequest.getUniversityAttended())
                                                .degreeObtained(educationRequest.getDegreeObtained())
                                                .courseOfStudy(educationRequest.getCourseOfStudy())
                                                .yearOfGraduation(educationRequest.getYearOfGraduation())
                                                .yearOfAdmission(educationRequest.getYearOfAdmission())
                                                .gradeObtained(educationRequest.getGradeObtained());

                                MultipartFile certificate = educationRequest.getCertificateKey() == null
                                                ? null
                                                : files.get(educationRequest.getCertificateKey());

                                if (certificate != null && !certificate.isEmpty()) {
                                        try {
                                                Documents doc = Documents.builder()
                                                                .document(certificate.getBytes())
                                                                .documentName(educationRequest.getUniversityAttended()
                                                                                + " Certificate")
                                                                .staffId(request.getStaffId())
                                                                .contentType(certificate.getContentType())
                                                                .build();

                                                listOfDocuments.add(doc);

                                        } catch (IOException e) {
                                                throw new RuntimeException("Failed to process education certificate",
                                                                e);
                                        }
                                }

                                StaffEducation education = educationBuilder.build();

                                kys.addEducationRecord(education);
                        });
                }
                SalaryEntity salary = SalaryEntity.builder()
                                .staffId(request.getStaffId())
                                .payGrade(request.getPayGrade())
                                .payGroup(request.getPayGroup())
                                .grossSalary(request.getGrossSalary())
                                .build();

                EmployeeEntity manager = getEntity(request.getDepartment());

                if (request.getDocumentRequests() != null) {
                        for (DocumentRequest dc : request.getDocumentRequests()) {

                                MultipartFile file = dc.getFileKey() == null ? null : files.get(dc.getFileKey());

                                if (file != null && !file.isEmpty()) {
                                        try {
                                                Documents doc = Documents.builder()
                                                                .document(file.getBytes())
                                                                .documentName(dc.getDocumentName())
                                                                .staffId(request.getStaffId())
                                                                .contentType(file.getContentType())
                                                                .build();

                                                listOfDocuments.add(doc);

                                        } catch (IOException e) {
                                                throw new RuntimeException(
                                                                "Failed saving document " + dc.getDocumentName(), e);
                                        }
                                }
                        }
                }

                EmployeeEntity user = EmployeeEntity.builder()
                                .staffId(request.getStaffId())
                                .personalEmail(request.getPersonalEmail())
                                .workEmail(request.getWorkEmail())
                                .firstName(request.getFirstName())
                                .lastName(request.getLastName())
                                .middleName(request.getMiddleName())
                                .phoneNumber(request.getPhoneNumber())
                                .gender(request.getGender())
                                .password(encoder.encode("Northwest123"))
                                .dateOfBirth(request.getDateOfBirth())
                                .dateOfEmployment(request.getDateOfEmployment())
                                .jobRole(request.getJobRole())
                                .department(request.getDepartment())
                                .contractType(request.getContractType())
                                .location(request.getLocation())
                                .bankName(request.getBankName())
                                .accountNumber(request.getAccountNumber())
                                .bvn(request.getBvn())
                                .confirmed(request.isConfirmed())
                                .taxIdentificationNumber(request.getTaxIdentificationNumber())
                                .pfaAdministrator(request.getPfaAdministrator())
                                .rsaNumber(request.getRsaNumber())

                                .managerId(manager.getStaffId())
                                .managerName(manager == null ? null
                                                : manager.getFirstName() + " " + manager.getLastName())

                                .kysEntity(kys)
                                .salaryEntity(salary)
                                .roles(request.getAccessRoles() == null
                                                || request.getAccessRoles().isEmpty()
                                                                ? new HashSet<>(Set.of(AccessRoles.USER))
                                                                : new HashSet<>(request.getAccessRoles()))
                                .build();

                for (Documents doc : listOfDocuments) {
                        user.addDocuments(doc);
                }

                employeeRepository.save(user);

                return ApiResponse.success("User created successfully");

        }

        @Transactional
        public ApiResponse<String> createAppraisalcycle(
                        AppraisalCycleRequest request) {

                if (appraisalCycleRepository.existsByAppraisalYear(
                                request.getAppraisalYear())) {
                        return ApiResponse.error("Appraisal Year already exists");
                }

                if (!request.getSubmissionDeadLine().isBefore(request.getSelfAppraisalDeadLine())) {
                        return ApiResponse.error("Submission deadline must be before Self-Appraisal deadline");
                }

                if (!request.getSelfAppraisalDeadLine().isBefore(request.getEndDate())) {
                        return ApiResponse.error("Self-Appraisal deadline must be before End Date");
                }

                if (!request.getStartDate().isBefore(request.getSubmissionDeadLine())) {
                        return ApiResponse.error("Submission deadline must be after Start Date");
                }

                AppraisalCycle cycle = AppraisalCycle.builder()
                                .id(UUID.randomUUID().toString())
                                .title(request.getTitle())
                                .isActive(true)
                                .createdAt(LocalDateTime.now())
                                .startDate(request.getStartDate())
                                .endDate(request.getEndDate())
                                .appraisalYear(request.getAppraisalYear())
                                .submissionDeadLine(request.getSubmissionDeadLine())
                                .selfAppraisalDeadLine(request.getSelfAppraisalDeadLine())
                                .build();

                cycle = appraisalCycleRepository.save(cycle);

                List<EmployeeEntity> employees = employeeRepository.findByConfirmedAndStatus(true, true);

                List<PerformanceReview> reviews = new ArrayList<>();

                for (EmployeeEntity employee : employees) {
                        if ("E-001".equals(employee.getStaffId())) {
                                continue;
                        }

                        PerformanceReview review = PerformanceReview.builder()
                                        .staffId(employee.getStaffId())
                                        .reviewerId(getId(employee.getDepartment(), "line", employee.getStaffId())
                                                        .staffId())
                                        .counterSignersId(getId(employee.getDepartment(), "hod", employee.getStaffId())
                                                        .staffId())
                                        .startDate(request.getStartDate())
                                        .endDate(request.getEndDate())
                                        .appraisalYear(request.getAppraisalYear())
                                        .status(ReviewStatus.CREATED)
                                        .appraisalCycle(cycle)
                                        .reviewerName(getId(employee.getDepartment(), "line", employee.getStaffId())
                                                        .name())
                                        .counterSignerName(getId(employee.getDepartment(), "hod", employee.getStaffId())
                                                        .name())
                                        .name(employee.getFirstName() + " " + employee.getLastName())
                                        .selfAppraisalDeadLine(request.getSelfAppraisalDeadLine())
                                        .submissionDeadLine(request.getSubmissionDeadLine())
                                        .build();

                        reviews.add(review);
                }

                if (!reviews.isEmpty()) {
                        performanceReviewRepository.saveAll(reviews);
                }

                graphMailService.sendEmailAsync(employees, cycle);

                return ApiResponse.success(
                                "Appraisal Cycle Created Successfully. "
                                                + reviews.size() + " performance reviews generated.");
        }

        private DepartmentResponse getId(String department, String identifier, String staffId) {

                if (departmentRepository.existsByHodStaffId(staffId)) {
                        return DepartmentResponse.builder()
                                        .name("WINNIFRED AKPANI")
                                        .staffId("E-001")
                                        .build();
                }

                Departments dept = departmentRepository.findByDepartment(department)
                                .orElseThrow(() -> new ApplicationException(
                                                "Department not found: " + department));

                if ("hod".equalsIgnoreCase(identifier)) {
                        return DepartmentResponse.builder()
                                        .name(dept.getHodName())
                                        .staffId(dept.getHodStaffId())
                                        .build();
                }
                return DepartmentResponse.builder()
                                .name(dept.getLineManagerName())
                                .staffId(dept.getLineManagerStaffId())
                                .build();

        }

        private EmployeeEntity getEntity(String department) {
                Departments dept = departmentRepository.findByDepartment(department)
                                .orElseThrow(() -> new ApplicationException(
                                                "Department not found: " + department));

                EmployeeEntity employeeEntity = employeeRepository.findByStaffId(dept.getLineManagerStaffId())
                                .orElse(new EmployeeEntity());

                return employeeEntity;

        }

        @Transactional
        public ApiResponse<String> deleteAppraisalCycle(String year) {
                AppraisalCycle appraisalCycle = appraisalCycleRepository.findByAppraisalYear(year).orElse(null);

                if (appraisalCycle == null) {
                        return ApiResponse.error("Appraisal Cycle not found");
                }

                if (!appraisalCycle.isActive()) {
                        return ApiResponse.error("Cycle already ended. Cannot be deleted");
                }

                appraisalCycleRepository.delete(appraisalCycle);

                return ApiResponse.success("Cycle deleted successfuly");

        }

        public ApiResponse<String> editAppraisalCycle(String year, LocalDate date, String identifier) {

                AppraisalCycle appraisalCycle = appraisalCycleRepository.findByAppraisalYear(year)
                                .orElse(null);

                if (appraisalCycle == null) {
                        return ApiResponse.error("Appraisal year not found");
                }

                if (date == null) {
                        return ApiResponse.error("Date cannot be empty");
                }

                LocalDate startDate = appraisalCycle.getStartDate();
                LocalDate submissionDeadline = appraisalCycle.getSubmissionDeadLine();
                LocalDate selfAppraisalDeadline = appraisalCycle.getSelfAppraisalDeadLine();
                LocalDate endDate = appraisalCycle.getEndDate();

                if ("END".equalsIgnoreCase(identifier)) {
                        endDate = date;
                } else if ("SUB".equalsIgnoreCase(identifier)) {
                        submissionDeadline = date;
                } else if ("SELF".equalsIgnoreCase(identifier)) {
                        selfAppraisalDeadline = date;
                } else {
                        return ApiResponse.error("Invalid date identifier. Use END, SUB or SELF");
                }

                if (!submissionDeadline.isBefore(selfAppraisalDeadline)) {
                        return ApiResponse.error("Submission deadline must be before Self-Appraisal deadline");
                }

                if (!selfAppraisalDeadline.isBefore(endDate)) {
                        return ApiResponse.error("Self-Appraisal deadline must be before End Date");
                }

                if (!startDate.isBefore(submissionDeadline)) {
                        return ApiResponse.error("Submission deadline must be after Start Date");
                }

                if ("END".equalsIgnoreCase(identifier)) {

                        appraisalCycle.setEndDate(date);
                        appraisalCycle.setActive(true);

                        for (PerformanceReview pr : appraisalCycle.getPerformanceReviews()) {
                                pr.setEndDate(date);
                        }

                } else if ("SUB".equalsIgnoreCase(identifier)) {

                        appraisalCycle.setSubmissionDeadLine(date);

                        for (PerformanceReview pr : appraisalCycle.getPerformanceReviews()) {
                                pr.setSubmissionDeadLine(date);
                        }

                } else if ("SELF".equalsIgnoreCase(identifier)) {

                        appraisalCycle.setSelfAppraisalDeadLine(date);

                        for (PerformanceReview pr : appraisalCycle.getPerformanceReviews()) {
                                pr.setSelfAppraisalDeadLine(date);
                        }
                }

                appraisalCycleRepository.save(appraisalCycle);

                return ApiResponse.success("Date extended successfully");
        }

        public ApiResponse<byte[]> exportAppraisal(int performanceId) {
                PerformanceReview performanceReview = performanceReviewRepository.findById(performanceId).orElse(null);

                if (performanceReview == null) {
                        return ApiResponse.error("Performance Review not found");
                }

                EmployeeEntity employeeEntity = employeeRepository.findByStaffId(performanceReview.getStaffId())
                                .orElse(null);

                if (employeeEntity == null) {
                        return ApiResponse.error("Staff Not Found");
                }

                List<ObjectiveExportDto> listOfObjectiveExportDtos = new ArrayList<>();

                for (Objectives obj : performanceReview.getObjectives()) {
                        ObjectiveExportDto dto = ObjectiveExportDto.builder()
                                        .title(obj.getTitle())
                                        .description(obj.getTarget())
                                        .weight(obj.getWeight())
                                        .staffRating(obj.getStaffSelfRating())
                                        .reviewerRating(obj.getReviewerRating())
                                        .build();

                        listOfObjectiveExportDtos.add(dto);

                }

                List<BehaviourExportDto> listOfBehaviourExportDtos = new ArrayList<>();

                for (BehaviouralAssessment bh : performanceReview.getAssessments()) {
                        BehaviourExportDto behaviourExportDto = BehaviourExportDto.builder()
                                        .coreValue(bh.getCoreValue())
                                        .weight(bh.getWeight())
                                        .staffRating(bh.getSelfRating())
                                        .reviewerRating(bh.getReviewerRating())
                                        .build();
                        listOfBehaviourExportDtos.add(behaviourExportDto);

                }

                AppraisalExportDto exportData = AppraisalExportDto.builder()
                                .employeeName(employeeEntity.getLastName() + " " + employeeEntity.getFirstName())
                                .staffId(performanceReview.getStaffId())
                                .jobRole(employeeEntity.getJobRole())
                                .department(employeeEntity.getDepartment())
                                .appraisalYear(performanceReview.getAppraisalYear())
                                .appraisalDate(formatLocalDateTime(performanceReview.getReviewedAt()))
                                .staffFinalScore(performanceReview.getEmployeeFinalScore())
                                .reviewerFinalScore(performanceReview.getSupervisorFinalScore())
                                .reviewerObjectiveScore(performanceReview.getSupervisorObjectiveScore())
                                .reviewerBehaviouralScore(performanceReview.getSupervisorBehaviouralScore())
                                .lineManagerComment(performanceReview.getReviewerComment())
                                .counterSignerComment(performanceReview.getCounterSignersComment())
                                .lineManagerRecommendation(String.valueOf(performanceReview.getReviewerSuggestion()))
                                .counterSignerRecommendation(
                                                String.valueOf(performanceReview.getCounterSignerSuggestion()))
                                .objectives(listOfObjectiveExportDtos)
                                .behaviours(listOfBehaviourExportDtos)
                                .reviewerName(performanceReview.getReviewerName())
                                .counterSignerName(performanceReview.getCounterSignerName())
                                .build();

                String html = exportReport.generateAppraisalExport(exportData);

                try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

                        PdfRendererBuilder builder = new PdfRendererBuilder();

                        builder.useFastMode();
                        builder.withHtmlContent(html, null);
                        builder.toStream(outputStream);
                        builder.run();

                        return ApiResponse.success(exportData.employeeName(), outputStream.toByteArray());

                } catch (Exception e) {
                        throw new RuntimeException("Failed to generate appraisal PDF", e);
                }

        }

        private String formatLocalDateTime(LocalDateTime dateTime) {
                if (dateTime == null) {
                        return null;
                }

                int day = dateTime.getDayOfMonth();

                String suffix = switch (day % 100) {
                        case 11, 12, 13 -> "th";
                        default -> switch (day % 10) {
                                case 1 -> "st";
                                case 2 -> "nd";
                                case 3 -> "rd";
                                default -> "th";
                        };
                };

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM, yyyy", Locale.ENGLISH);

                return day + suffix + " " + dateTime.format(formatter);
        }

        public ApiResponse<String> changeHodOrSupervisor(DepartmentRequest request) {
                Departments department = departmentRepository.findByDepartment(request.getDepartment().toUpperCase())
                                .orElse(null);
                if (department == null) {
                        return ApiResponse.error("Department not found");
                }

                boolean employeeExists = employeeRepository.existsByStaffId(request.getStaffId());

                if (!employeeExists) {
                        return ApiResponse.error("Employee Staff Id not found");
                }

                if ("HOD".equalsIgnoreCase(request.getIdentifier())) {
                        List<EmployeeEntity> listOfEmployees = employeeRepository
                                        .findByDepartment(request.getDepartment());

                        if (!listOfEmployees.isEmpty()) {
                                for (EmployeeEntity emp : listOfEmployees) {
                                        if (emp.isStatus()) {
                                                emp.setManagerName(request.getName());
                                                emp.setManagerId(request.getStaffId());
                                                emp.getRoles().add(AccessRoles.SUPERVISOR);
                                        }

                                }
                                employeeRepository.saveAll(listOfEmployees);
                        }
                        department.setHodStaffId(request.getStaffId());
                        department.setHodName(request.getName());
                } else {
                        department.setLineManagerStaffId(request.getStaffId());
                        department.setLineManagerName(request.getName());
                }

                departmentRepository.save(department);

                return ApiResponse.success(request.getIdentifier() + " changed successfully");

        }

        public ApiResponse<String> createDepartment(String department) {

                boolean departmentExists = departmentRepository.existsByDepartmentIgnoreCase(department);

                if (departmentExists) {
                        return ApiResponse.error(department + " already exists");
                }

                Departments dpt = new Departments();
                dpt.setDepartment(department.toUpperCase());

                departmentRepository.save(dpt);

                return ApiResponse.success(department + " created");

        }

        public ApiResponse<String> resetPassword(String staffId) {
                EmployeeEntity employeeEntity = employeeRepository.findByStaffId(staffId).orElse(null);

                if (employeeEntity == null) {
                        return ApiResponse.error("Staff Id not found");
                }

                employeeEntity.setPassword(encoder.encode("Northwest123"));
                employeeRepository.save(employeeEntity);

                return ApiResponse.success("Password changed succesfully");
        }

        public ApiResponse<byte[]> exportEmployeeInfo(String staffId) {

                EmployeeEntity emp = employeeRepository.findByStaffId(staffId).orElse(null);

                if (emp == null) {
                        return ApiResponse.error("Employee not found");
                }
                List<EducationExportDto> listOfEducationExportDto = new ArrayList<>();

                for (StaffEducation stf : emp.getKysEntity().getEducationRecords()) {
                        EducationExportDto edu = EducationExportDto.builder()
                                        .universityAttended(stf.getUniversityAttended())
                                        .courseOfStudy(stf.getCourseOfStudy())
                                        .degreeObtained(stf.getDegreeObtained())
                                        .yearOfAdmission(stf.getYearOfAdmission())
                                        .yearOfGraduation(stf.getYearOfGraduation())
                                        .gradeObtained(stf.getGradeObtained())
                                        .build();
                        listOfEducationExportDto.add(edu);

                }

                EmployeeProfileExportDto emExportDto = EmployeeProfileExportDto.builder()
                                .staffId(staffId)
                                .fullName(emp.getLastName() + " " + emp.getFirstName())
                                .personalEmail(emp.getPersonalEmail())
                                .workEmail(emp.getWorkEmail())
                                .phoneNumber(emp.getPhoneNumber())
                                .gender(emp.getGender())
                                .dateOfBirth(emp.getDateOfBirth())
                                .department(emp.getDepartment())
                                .jobRole(emp.getJobRole())
                                .contractType(emp.getContractType())
                                .location(emp.getLocation())
                                .dateOfEmployment(emp.getDateOfEmployment())
                                .managerName(emp.getManagerName())
                                .maritalStatus(emp.getKysEntity().getMaritalStatus())
                                .nationality(emp.getKysEntity().getNationality())
                                .stateOfOrigin(emp.getKysEntity().getStateOfOrigin())
                                .residenceAddress(emp.getKysEntity().getResidenceAddress())
                                .nextOfKinName(emp.getKysEntity().getNextOfKinName())
                                .nextOfKinPhoneNumber(emp.getKysEntity().getNextOfKinPhoneNumber())
                                .nextOfKinRelationship(emp.getKysEntity().getNextOfKinRelationship())
                                .nextOfKinAddress(emp.getKysEntity().getNextOfKinAddress())
                                .payGrade(emp.getSalaryEntity().getPayGrade())
                                .payGroup(emp.getSalaryEntity().getPayGroup())
                                .grossSalary(String.valueOf(emp.getSalaryEntity().getGrossSalary()))
                                .education(listOfEducationExportDto)
                                .build();

                String html = employeeProfileReport.generate(emExportDto);

                try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

                        PdfRendererBuilder builder = new PdfRendererBuilder();

                        builder.useFastMode();
                        builder.withHtmlContent(html, null);
                        builder.toStream(outputStream);
                        builder.run();

                        return ApiResponse.success(emExportDto.fullName(), outputStream.toByteArray());

                } catch (Exception e) {
                        throw new RuntimeException("Failed to generate employee PDF", e);
                }

        }

        public ApiResponse<String> sendObjectivesReminder() {

                String appraisalYear = String.valueOf(LocalDate.now().getYear());

                AppraisalCycle cycle = appraisalCycleRepository.findByAppraisalYear(appraisalYear).orElse(null);

                if (cycle == null) {
                        return ApiResponse.error("Appraisal year not found");
                }

                List<EmployeeEntity> listOfEmployees = employeeRepository.findByConfirmedAndStatus(true, true);

                graphMailService.sendObjectiveReminderAsync(listOfEmployees, cycle);

                return ApiResponse.success("Reminder Sent");

        }

        public ApiResponse<String> sendSelfAppraisalReminder() {

                String appraisalYear = String.valueOf(LocalDate.now().getYear());

                AppraisalCycle cycle = appraisalCycleRepository.findByAppraisalYear(appraisalYear).orElse(null);

                if (cycle == null) {
                        return ApiResponse.error("Appraisal year not found");
                }

                List<EmployeeEntity> listOfEmployees = employeeRepository.findByConfirmedAndStatus(true, true);

                graphMailService.sendSelfAppraisalReminderAsync(listOfEmployees, cycle);

                return ApiResponse.success("Reminder Sent");

        }

        public ApiResponse<String> sendRemindersToSupervisors() {

                String appraisalYear = String.valueOf(LocalDate.now().getYear());

                AppraisalCycle cycle = appraisalCycleRepository.findByAppraisalYear(appraisalYear).orElse(null);

                if (cycle == null) {
                        return ApiResponse.error("Appraisal year not found");
                }

                Set<String> supervisors = new HashSet<>();

                List<PerformanceReview> allReviews = performanceReviewRepository.findByAppraisalYear(appraisalYear);

                for (PerformanceReview pReview : allReviews) {

                        if (pReview.getReviewerId() != null) {
                                supervisors.add(pReview.getReviewerId());
                        }

                        if (pReview.getCounterSignersId() != null) {
                                supervisors.add(pReview.getCounterSignersId());
                        }
                }

                if (supervisors.isEmpty()) {
                        return ApiResponse.error("No supervisors found for this appraisal year");
                }

                List<EmployeeEntity> employees = employeeRepository.findAllByStaffIdIn(supervisors);

                graphMailService.sendReminderToSupervisorsAsync(employees, cycle);

                return ApiResponse.success("Reminder Sent");

        }

        public ApiResponse<byte[]> downloadEmployeeDocuments(int id) {
                Documents documents = documentRepository.findById(id).orElse(null);

                if (documents == null) {
                        return ApiResponse.error("Document id not found");
                }
                if (documents.getDocument() == null || documents.getDocument().length == 0) {
                        return ApiResponse.error("Document is empty");
                }

                return ApiResponse.success("document retrieved", documents.getDocument());

        }

        @Transactional
        public ApiResponse<String> updateEmployee(EditableEmployeeRequest request, Map<String, MultipartFile> files) {
                EmployeeEntity employeeEntity = employeeRepository.findByStaffId(request.staffId()).orElse(null);

                if (employeeEntity == null) {
                        return ApiResponse.error("Staff id not found");
                }

                employeeEntity.setFirstName(request.firstName());
                employeeEntity.setLastName(request.lastName());
                employeeEntity.setMiddleName(request.middleName());
                employeeEntity.setContractType(request.contractType());
                employeeEntity.setPhoneNumber(request.phoneNumber());
                employeeEntity.setLocation(request.location());
                employeeEntity.setDepartment(request.department());
                employeeEntity.setJobRole(request.jobRole());
                employeeEntity.setConfirmed(request.confirmed());
                employeeEntity.getSalaryEntity().setPayGroup(request.payGroup());
                employeeEntity.getSalaryEntity().setPayGrade(request.payGrade());
                employeeEntity.getSalaryEntity().setGrossSalary(request.grossSalary());
                employeeEntity.setBankName(request.bankName());
                employeeEntity.setAccountNumber(request.accountNumber());
                employeeEntity.setBvn(request.bvn());
                employeeEntity.setTaxIdentificationNumber(request.taxIdentificationNumber());
                employeeEntity.setRsaNumber(request.rsaNumber());
                employeeEntity.setPfaAdministrator(request.pfaAdministrator());
                employeeEntity.getKysEntity().setMaidenName(request.maidenName());
                employeeEntity.getKysEntity().setMaritalStatus(request.maritalStatus());
                employeeEntity.getKysEntity().setReligion(request.religion());
                employeeEntity.getKysEntity().setSpousePhoneNumber(request.spousePhoneNumber());
                employeeEntity.getKysEntity().setNumberOfChildren(request.numberOfChildren());
                employeeEntity.getKysEntity().setEthnicity(request.ethnicity());
                employeeEntity.getKysEntity().setAlternatePhoneNumber(request.alternatePhoneNumber());
                employeeEntity.getKysEntity().setAlternateEmail(request.alternateEmail());
                employeeEntity.getKysEntity().setLga(request.lga());
                employeeEntity.getKysEntity().setStateOfOrigin(request.stateOfOrigin());
                employeeEntity.getKysEntity().setResidenceAddress(request.residenceAddress());
                employeeEntity.getKysEntity().setPermanentAddress(request.permanentAddress());
                employeeEntity.getKysEntity().setNextOfKinName(request.nextOfKinName());
                employeeEntity.getKysEntity().setNextOfKinAddress(request.nextOfKinAddress());
                employeeEntity.getKysEntity().setNextOfKinRelationship(request.nextOfKinRelationship());


                List<Documents> listOfDocuments = new ArrayList<>();

                if (request.educationRecords() != null) {
                        request.educationRecords().forEach(educationRequest -> {

                                StaffEducation.StaffEducationBuilder educationBuilder = StaffEducation.builder()
                                                .staffId(request.staffId())
                                                .universityAttended(educationRequest.getUniversityAttended())
                                                .degreeObtained(educationRequest.getDegreeObtained())
                                                .courseOfStudy(educationRequest.getCourseOfStudy())
                                                .yearOfGraduation(educationRequest.getYearOfGraduation())
                                                .yearOfAdmission(educationRequest.getYearOfAdmission())
                                                .gradeObtained(educationRequest.getGradeObtained());

                                MultipartFile certificate = educationRequest.getCertificateKey() == null
                                                ? null
                                                : files.get(educationRequest.getCertificateKey());

                                if (certificate != null && !certificate.isEmpty()) {
                                        try {
                                                Documents doc = Documents.builder()
                                                                .document(certificate.getBytes())
                                                                .documentName(educationRequest.getUniversityAttended()
                                                                                + " Certificate")
                                                                .staffId(request.staffId())
                                                                .contentType(certificate.getContentType())
                                                                .build();

                                                listOfDocuments.add(doc);

                                        } catch (IOException e) {
                                                throw new RuntimeException("Failed to process education certificate",
                                                                e);
                                        }
                                }

                                StaffEducation education = educationBuilder.build();

                                employeeEntity.getKysEntity().addEducationRecord(education);
                        });
                }

                if (request.documentRequests() != null) {
                        for (DocumentRequest dc : request.documentRequests()) {

                                MultipartFile file = dc.getFileKey() == null ? null : files.get(dc.getFileKey());

                                if (file != null && !file.isEmpty()) {
                                        try {
                                                Documents doc = Documents.builder()
                                                                .document(file.getBytes())
                                                                .documentName(dc.getDocumentName())
                                                                .staffId(request.staffId())
                                                                .contentType(file.getContentType())
                                                                .build();

                                                listOfDocuments.add(doc);

                                        } catch (IOException e) {
                                                throw new RuntimeException(
                                                                "Failed saving document " + dc.getDocumentName(), e);
                                        }
                                }
                        }
                }

                for (Documents doc : listOfDocuments) {
                        employeeEntity.addDocuments(doc);
                }

                employeeRepository.save(employeeEntity);

                return ApiResponse.success("User update successfully");

        }

}

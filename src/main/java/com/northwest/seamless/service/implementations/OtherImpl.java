package com.northwest.seamless.service.implementations;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.northwest.seamless.dtos.records.EditableEmployeeResponse;
import com.northwest.seamless.dtos.response.ApiResponse;
import com.northwest.seamless.dtos.response.CelebrationResponse;
import com.northwest.seamless.dtos.response.DocumentResponse;
import com.northwest.seamless.dtos.response.EmployeeResponse;
import com.northwest.seamless.entity.hris.Departments;
import com.northwest.seamless.entity.hris.Documents;
import com.northwest.seamless.entity.hris.EmployeeEntity;
import com.northwest.seamless.entity.hris.PayGrades;
import com.northwest.seamless.entity.hris.PublicHolidays;
import com.northwest.seamless.exceptions.ApplicationException;
import com.northwest.seamless.repository.DepartmentRepository;
import com.northwest.seamless.repository.DocumentRepository;
import com.northwest.seamless.repository.EmployeeEntityRepository;
import com.northwest.seamless.repository.PayGradesRepository;
import com.northwest.seamless.repository.PublicHolidayRepository;
import com.northwest.seamless.service.interfaces.OtherService;
import com.northwest.seamless.utils.EmployeeSpecification;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtherImpl implements OtherService {

    private final EmployeeEntityRepository employeeEntityRepository;
    private final DepartmentRepository departmentRepository;
    private final PayGradesRepository payGradesRepository;
    private final PublicHolidayRepository publicHolidayRepository;
    private final DocumentRepository documentRepository;
    private final ModelMapper mapper;

    public ApiResponse<List<EmployeeResponse>> findEmployeeDetails(boolean isActive) {

        List<EmployeeEntity> employeeEntities;

        if (isActive) {
            employeeEntities = employeeEntityRepository.findByStatus(true);

        } else {
            employeeEntities = employeeEntityRepository.findByStatus(false);

        }

        List<EmployeeResponse> listOfResponse = new ArrayList<>();

        for (EmployeeEntity em : employeeEntities) {
            EmployeeResponse response = new EmployeeResponse();

            response.setName(em.getFirstName() + " " + em.getLastName());
            response.setWorkEmail(em.getWorkEmail());
            response.setSupervisor(em.getManagerName());
            response.setDateOfBirth(em.getDateOfBirth());
            response.setJobRole(em.getJobRole());
            response.setGender(em.getGender());
            response.setDepartment(em.getDepartment());
            response.setLocation(em.getLocation());
            response.setStaffId(em.getStaffId());
            response.setWorkAnniversary(formatWorkAnniversary(em.getDateOfEmployment()));
            response.setReasonForDeactivation(em.getReasonForDeactivation());
            response.setPhoneNumber(em.getPhoneNumber());
            response.setPersonalEmail(em.getPersonalEmail());
            response.setPayGroup(em.getSalaryEntity().getPayGroup());
            response.setPayGrade(em.getSalaryEntity().getPayGrade());
            response.setGrossSalary(em.getSalaryEntity().getGrossSalary());

            listOfResponse.add(response);
        }

        return ApiResponse.success("success", listOfResponse);

    }

    private String formatWorkAnniversary(LocalDate employmentDate) {
        if (employmentDate == null) {
            return null;
        }

        int day = employmentDate.getDayOfMonth();

        String suffix;
        if (day >= 11 && day <= 13) {
            suffix = "th";
        } else {
            switch (day % 10) {
                case 1 -> suffix = "st";
                case 2 -> suffix = "nd";
                case 3 -> suffix = "rd";
                default -> suffix = "th";
            }
        }

        String month = employmentDate.format(
                DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH));

        return day + suffix + " " + month;
    }

    public ApiResponse<List<CelebrationResponse>> findCelebrations(String type, String period) {
        LocalDate[] range = getCelebrationDateRange(period);

        LocalDate startDate = range[0];
        LocalDate endDate = range[1];

        Specification<EmployeeEntity> specification = EmployeeSpecification.celebrations(
                type,
                startDate,
                endDate);

        List<EmployeeEntity> employees = employeeEntityRepository.findAll(specification);

        List<CelebrationResponse> celebrations = new ArrayList<>();

        for (EmployeeEntity employee : employees) {

            LocalDate dateOfBirth = employee.getDateOfBirth();

            LocalDate dateOfEmployment = employee.getDateOfEmployment();

            // Check birthday
            if ("ALL".equals(type)
                    || "BIRTHDAY".equals(type)) {

                LocalDate birthdayOccurrence = findCelebrationOccurrence(
                        dateOfBirth,
                        startDate,
                        endDate);

                if (birthdayOccurrence != null) {

                    celebrations.add(
                            CelebrationResponse.builder()
                                    .name(employee.getFirstName() + " "
                                            + employee.getLastName())
                                    .jobRole(employee.getJobRole())
                                    .department(employee.getDepartment())
                                    .celebrationType("BIRTHDAY")
                                    .celebrationDate(birthdayOccurrence)
                                    .yearsOfService(null)
                                    .build());
                }
            }

            // Check work anniversary
            if ("ALL".equals(type)
                    || "WORK_ANNIVERSARY".equals(type)) {

                LocalDate anniversaryOccurrence = findCelebrationOccurrence(
                        dateOfEmployment,
                        startDate,
                        endDate);

                if (anniversaryOccurrence != null) {

                    int yearsOfService = anniversaryOccurrence.getYear()
                            - dateOfEmployment.getYear();

                    celebrations.add(
                            CelebrationResponse.builder()
                                    .name(employee.getFirstName() + " " + employee.getLastName())
                                    .jobRole(employee.getJobRole())
                                    .department(employee.getDepartment())
                                    .celebrationType("WORK_ANNIVERSARY")
                                    .celebrationDate(anniversaryOccurrence)
                                    .yearsOfService(yearsOfService)
                                    .build());
                }
            }
        }

        celebrations.sort(
                Comparator.comparing(
                        CelebrationResponse::getCelebrationDate));

        return ApiResponse.success(
                "Celebrations retrieved successfully",
                celebrations);

    }

    private LocalDate[] getCelebrationDateRange(
            String period) {

        LocalDate today = LocalDate.now(
                ZoneId.of("Africa/Lagos"));

        return switch (period.toUpperCase()) {

            case "TODAY" -> new LocalDate[] {
                    today,
                    today
            };

            case "NEXT_FIVE_DAYS" -> new LocalDate[] {
                    today,
                    today.plusDays(4)
            };

            case "THIS_WEEK" -> new LocalDate[] {
                    today.with(
                            TemporalAdjusters.previousOrSame(
                                    DayOfWeek.MONDAY)),
                    today.with(
                            TemporalAdjusters.nextOrSame(
                                    DayOfWeek.SUNDAY))
            };

            case "THIS_MONTH" -> new LocalDate[] {
                    today.withDayOfMonth(1),
                    today.withDayOfMonth(
                            today.lengthOfMonth())
            };

            default -> throw new ApplicationException(
                    "Invalid celebration period");
        };
    }

    private LocalDate findCelebrationOccurrence(
            LocalDate originalDate,
            LocalDate startDate,
            LocalDate endDate) {

        if (originalDate == null) {
            return null;
        }

        for (int year = startDate.getYear(); year <= endDate.getYear(); year++) {

            try {
                LocalDate occurrence = LocalDate.of(
                        year,
                        originalDate.getMonthValue(),
                        originalDate.getDayOfMonth());

                if (!occurrence.isBefore(startDate)
                        && !occurrence.isAfter(endDate)) {

                    return occurrence;
                }

            } catch (DateTimeException exception) {

                throw new ApplicationException("DateTime Exception thrown");
            }
        }

        return null;
    }

    public ApiResponse<List<Departments>> getDepartments() {
        List<Departments> listOfDepartments = departmentRepository.findAll();
        return ApiResponse.success("success", listOfDepartments);
    }

    public ApiResponse<List<PayGrades>> getPayGrades() {
        List<PayGrades> listOfpPayGrades = payGradesRepository.findAll(Sort.by("payGrade").ascending());
        return ApiResponse.success("success", listOfpPayGrades);
    }

    public ApiResponse<List<PublicHolidays>> getPublicHolidays() {

        return ApiResponse.success("success", publicHolidayRepository.findAll());
    }

    public ApiResponse<List<DocumentResponse>> getUserDocuments(String staffId) {

        List<Documents> listOfDocuments = documentRepository.findByStaffId(staffId);
        List<DocumentResponse> responses = new ArrayList<>();

        for (Documents doc : listOfDocuments) {
            responses.add(mapper.map(doc, DocumentResponse.class));
        }

        return ApiResponse.success("documents retrieved", responses);

    }

    public ApiResponse<EditableEmployeeResponse> getEditableEmployeeResponse(String staffId) {
        EmployeeEntity emp = employeeEntityRepository.findByStaffId(staffId).orElse(null);

        if (emp == null) {
            return ApiResponse.error("Staff Id not found");
        }

        EditableEmployeeResponse editableEmployeeResponse = EditableEmployeeResponse.builder()
                .firstName(emp.getFirstName()).lastName(emp.getLastName()).middleName(emp.getMiddleName())
                .contractType(emp.getContractType()).phoneNumber(emp.getPhoneNumber()).location(emp.getLocation())
                .department(emp.getDepartment()).jobRole(emp.getJobRole()).confirmed(emp.isConfirmed())
                .payGrade(emp.getSalaryEntity().getPayGrade()).payGroup(emp.getSalaryEntity().getPayGroup())
                .grossSalary(emp.getSalaryEntity().getGrossSalary()).bankName(emp.getBankName())
                .accountNumber(emp.getAccountNumber()).bvn(emp.getBvn())
                .taxIdentificationNumber(emp.getTaxIdentificationNumber())
                .pfaAdministrator(emp.getPfaAdministrator()).rsaNumber(emp.getRsaNumber())
                .roles(new ArrayList<>(emp.getRoles()))
                .maidenName(emp.getKysEntity().getMaidenName())
                .maritalStatus(emp.getKysEntity().getMaritalStatus()).religion(emp.getKysEntity().getReligion())
                .spousePhoneNumber(emp.getKysEntity().getSpousePhoneNumber())
                .numberOfChildren(emp.getKysEntity().getNumberOfChildren())
                .ethnicity(emp.getKysEntity().getEthnicity())
                .alternatePhoneNumber(emp.getKysEntity().getAlternatePhoneNumber())
                .alternateEmail(emp.getKysEntity().getAlternateEmail()).lga(emp.getKysEntity().getLga())
                .stateOfOrigin(emp.getKysEntity().getStateOfOrigin())
                .residenceAddress(emp.getKysEntity().getResidenceAddress())
                .permanentAddress(emp.getKysEntity().getPermanentAddress())
                .nextOfKinName(emp.getKysEntity().getNextOfKinName())
                .nextOfKinPhoneNumber(emp.getKysEntity().getNextOfKinPhoneNumber())
                .nextOfKinAddress(emp.getKysEntity().getNextOfKinAddress())
                .nextOfKinRelationship(emp.getKysEntity().getNextOfKinRelationship())
                .build();

                return ApiResponse.success("success", editableEmployeeResponse);

    }



        public ApiResponse<List<EmployeeResponse>> findEmployeeInSameDepartment() {

            String email = SecurityContextHolder.getContext().getAuthentication().getName();

            EmployeeEntity employee = employeeEntityRepository.findByWorkEmail(email).orElse(null);

            if(employee ==  null){
                return ApiResponse.error("User not found");
            }

        List<EmployeeEntity> employeeEntities = employeeEntityRepository.findByDepartment(employee.getDepartment());

        List<EmployeeResponse> listOfResponse = new ArrayList<>();

        for (EmployeeEntity em : employeeEntities) {
            EmployeeResponse response = new EmployeeResponse();

            response.setName(em.getFirstName() + " " + em.getLastName());
            response.setWorkEmail(em.getWorkEmail());
            response.setSupervisor(em.getManagerName());
            response.setDateOfBirth(em.getDateOfBirth());
            response.setJobRole(em.getJobRole());
            response.setGender(em.getGender());
            response.setDepartment(em.getDepartment());
            response.setLocation(em.getLocation());
            response.setStaffId(em.getStaffId());
            response.setWorkAnniversary(formatWorkAnniversary(em.getDateOfEmployment()));
            response.setReasonForDeactivation(em.getReasonForDeactivation());
            response.setPhoneNumber(em.getPhoneNumber());
            response.setPersonalEmail(em.getPersonalEmail());
            response.setPayGroup(em.getSalaryEntity().getPayGroup());
            response.setPayGrade(em.getSalaryEntity().getPayGrade());
            response.setGrossSalary(em.getSalaryEntity().getGrossSalary());

            listOfResponse.add(response);
        }

        return ApiResponse.success("success", listOfResponse);

    }


}

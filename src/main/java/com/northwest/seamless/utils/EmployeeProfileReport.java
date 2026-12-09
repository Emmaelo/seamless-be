package com.northwest.seamless.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import org.springframework.stereotype.Component;
import com.northwest.seamless.dtos.records.EducationExportDto;
import com.northwest.seamless.dtos.records.EmployeeProfileExportDto;

@Component
public class EmployeeProfileReport {

    public String generate(EmployeeProfileExportDto data) {

        StringBuilder html = new StringBuilder();

        String logo = getNorthwestLogo();

        html.append("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8"/>
                    <title>Employee Profile</title>

                    <style type="text/css">

                        @page {
                            size: A4 portrait;
                            margin: 22px 28px 28px 28px;
                        }

                        * {
                            box-sizing: border-box;
                        }

                        body {
                            font-family: Arial, Helvetica, sans-serif;
                            margin: 0;
                            padding: 0;
                            color: #26352C;
                            font-size: 10px;
                            background: #FFFFFF;
                        }

                        table {
                            width: 100%;
                            border-collapse: collapse;
                        }

                        .header {
                            border-bottom: 4px solid #8DBB50;
                            margin-bottom: 12px;
                        }

                        .header td {
                            padding: 13px;
                            vertical-align: middle;
                        }

                        .brand-area {
                            background-color: #064B2B;
                            color: #FFFFFF;
                        }

                        .brand-logo {
                            width: 85px;
                            height: auto;
                            display: block;
                            background: #FFFFFF;
                        }

                        .company-name {
                            font-size: 9px;
                            font-weight: bold;
                            letter-spacing: 1px;
                            color: #C8E2B4;
                        }

                        .employee-name {
                            font-size: 22px;
                            font-weight: bold;
                            color: #FFFFFF;
                            margin: 7px 0;
                        }

                        .employee-meta {
                            font-size: 10px;
                            color: #E5EEE7;
                            line-height: 1.6;
                        }

                        .status-badge {
                            display: inline-block;
                            background-color: #8DBB50;
                            color: #123D25;
                            padding: 5px 10px;
                            margin-top: 9px;
                            font-weight: bold;
                            font-size: 9px;
                        }

                        .report-caption {
                            text-align: right;
                            color: #718076;
                            padding: 5px 0 10px;
                            font-size: 9px;
                        }

                        .section-title {
                            background-color: #064B2B;
                            color: #FFFFFF;
                            padding: 9px 11px;
                            font-size: 11px;
                            font-weight: bold;
                            letter-spacing: 0.5px;
                            margin-top: 16px;
                            border-left: 4px solid #8DBB50;
                        }

                        .report-table {
                            width: 100%;
                            border-collapse: collapse;
                            margin-bottom: 8px;
                        }

                        .report-table td {
                            padding: 9px 8px;
                            border-bottom: 1px solid #E7ECE6;
                            color: #35443A;
                            vertical-align: middle;
                            line-height: 1.5;
                        }

                        .report-table td:first-child {
                            width: 34%;
                            color: #526A58;
                            font-weight: bold;
                            background-color: #F5F8F4;
                        }

                        .report-table th {
                            background-color: #EDF3EC;
                            color: #31533B;
                            text-align: left;
                            padding: 9px 7px;
                            border-bottom: 1px solid #D6E1D5;
                            font-size: 9px;
                            text-transform: uppercase;
                        }

                        .education-table td {
                            padding: 9px 7px;
                            border-bottom: 1px solid #E7ECE6;
                            color: #35443A;
                            vertical-align: middle;
                            line-height: 1.5;
                        }

                        .education-table tr:nth-child(even) td {
                            background-color: #F5F8F4;
                        }

                        .empty-record {
                            padding: 14px;
                            background-color: #F5F8F4;
                            border: 1px solid #DCE6DB;
                            color: #718076;
                            text-align: center;
                            font-size: 9px;
                        }

                        .footer {
                            border-top: 1px solid #DCE6DB;
                            margin-top: 22px;
                            padding-top: 8px;
                            color: #718076;
                            font-size: 8px;
                            text-align: center;
                        }

                        tr {
                            page-break-inside: avoid;
                        }

                        .section-title,
                        .brand-area,
                        .status-badge,
                        .report-table td:first-child,
                        .education-table th {
                            -webkit-print-color-adjust: exact;
                            print-color-adjust: exact;
                        }

                    </style>
                </head>

                <body>
                """);

        // =====================================================
        // HEADER
        // =====================================================

        html.append("""
                <table class="header">
                    <tr>
                        <td class="brand-area" width="100%">
                            <table width="100%">
                                <tr>
                                    <td width="100">
                """);

        html.append("<img class='brand-logo' src='")
                .append(logo)
                .append("' />");

        html.append("""
                                    </td>
                                    <td>
                                        <div class="company-name">
                                            NORTHWEST PETROLEUM &amp; GAS COMPANY LIMITED
                                        </div>
                """);

        html.append("<div class='employee-name'>")
                .append(escape(valueOrNA(data.fullName())))
                .append("</div>");

        html.append("<div class='employee-meta'>")
                .append("STAFF ID: ")
                .append(escape(valueOrNA(data.staffId())))
                .append(" &#160; | &#160; ")
                .append(escape(valueOrNA(data.jobRole())))
                .append(" &#160; | &#160; ")
                .append(escape(valueOrNA(data.department())))
                .append("</div>");

        // If your DTO contains employee status, you can display it here.
        // Otherwise, remove this badge.

        html.append("""
                                        <span class="status-badge">
                                            STAFF PROFILE
                                        </span>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>
                """);

        html.append("<div class='report-caption'>")
                .append("EMPLOYEE RECORD")
                .append(" &#160; | &#160; ")
                .append("CONFIDENTIAL")
                .append("</div>");

        // =====================================================
        // 01 - STAFF INFORMATION
        // =====================================================

        html.append("""
                <div class="section-title">
                    01 &#160; STAFF INFORMATION
                </div>

                <table class="report-table">
                """);

        appendRow(html, "Staff ID", data.staffId());
        appendRow(html, "Full Name", data.fullName());
        appendRow(html, "Department", data.department());
        appendRow(html, "Job Role", data.jobRole());
        appendRow(html, "Date Employed", data.dateOfEmployment());
        appendRow(html, "Contract Type", data.contractType());
        appendRow(html, "Location", data.location());
        appendRow(html, "Line Manager", data.managerName());

        html.append("</table>");

        // =====================================================
        // 02 - PERSONAL INFORMATION
        // =====================================================

        html.append("""
                <div class="section-title">
                    02 &#160; PERSONAL INFORMATION
                </div>

                <table class="report-table">
                """);

        appendRow(html, "Gender", data.gender());
        appendRow(html, "Date of Birth", data.dateOfBirth());
        appendRow(html, "Marital Status", data.maritalStatus());
        appendRow(html, "Nationality", data.nationality());
        appendRow(html, "State of Origin", data.stateOfOrigin());

        html.append("</table>");

        // =====================================================
        // 03 - CONTACT INFORMATION
        // =====================================================

        html.append("""
                <div class="section-title">
                    03 &#160; CONTACT INFORMATION
                </div>

                <table class="report-table">
                """);

        appendRow(html, "Phone Number", data.phoneNumber());
        appendRow(html, "Personal Email", data.personalEmail());
        appendRow(html, "Work Email", data.workEmail());
        appendRow(html, "Residential Address", data.residenceAddress());

        html.append("</table>");

        // =====================================================
        // 04 - NEXT OF KIN
        // =====================================================

        html.append("""
                <div class="section-title">
                    04 &#160; NEXT OF KIN
                </div>

                <table class="report-table">
                """);

        appendRow(html, "Name", data.nextOfKinName());
        appendRow(html, "Phone Number", data.nextOfKinPhoneNumber());
        appendRow(html, "Relationship", data.nextOfKinRelationship());
        appendRow(html, "Address", data.nextOfKinAddress());

        html.append("</table>");

        // =====================================================
        // 05 - EDUCATIONAL BACKGROUND
        // =====================================================

        html.append("""
                <div class="section-title">
                    05 &#160; EDUCATIONAL BACKGROUND
                </div>

                <table class="education-table">
                    <thead>
                        <tr>
                            <th width="25%">Institution</th>
                            <th width="20%">Qualification</th>
                            <th width="20%">Course</th>
                            <th width="12%">Admission</th>
                            <th width="12%">Graduation</th>
                            <th width="11%">Grade</th>
                        </tr>
                    </thead>
                    <tbody>
                """);

        if (data.education() != null && !data.education().isEmpty()) {

            for (EducationExportDto e : data.education()) {

                html.append("<tr>")
                        .append("<td>").append(escape(valueOrNA(e.universityAttended()))).append("</td>")
                        .append("<td>").append(escape(valueOrNA(e.degreeObtained()))).append("</td>")
                        .append("<td>").append(escape(valueOrNA(e.courseOfStudy()))).append("</td>")
                        .append("<td>").append(escape(valueOrNA(e.yearOfAdmission()))).append("</td>")
                        .append("<td>").append(escape(valueOrNA(e.yearOfGraduation()))).append("</td>")
                        .append("<td>").append(escape(valueOrNA(e.gradeObtained()))).append("</td>")
                        .append("</tr>");
            }

        } else {

            html.append("""
                    <tr>
                        <td colspan="6" class="empty-record">
                            No educational records available
                        </td>
                    </tr>
                    """);
        }

        html.append("""
                    </tbody>
                </table>
                """);

        // =====================================================
        // 06 - COMPENSATION INFORMATION
        // =====================================================

        html.append("""
                <div class="section-title">
                    06 &#160; COMPENSATION INFORMATION
                </div>

                <table class="report-table">
                """);

        appendRow(html, "Pay Group", data.payGroup());
        appendRow(html, "Pay Grade", data.payGrade());
        appendRow(html, "Gross Salary", data.grossSalary());

        html.append("</table>");

        // =====================================================
        // FOOTER
        // =====================================================

        html.append("""
                <div class="footer">
                    NORTHWEST PETROLEUM &amp; GAS COMPANY LIMITED
                    &#160; | &#160;
                    CONFIDENTIAL EMPLOYEE PROFILE
                </div>

                </body>
                </html>
                """);

        return html.toString();
    }

    // =====================================================
    // REUSABLE TABLE ROW
    // =====================================================

    private void appendRow(StringBuilder html, String label, Object value) {

        html.append("<tr>")
                .append("<td>")
                .append(escape(label))
                .append("</td>")
                .append("<td>")
                .append(escape(valueOrNA(value)))
                .append("</td>")
                .append("</tr>");
    }

    // =====================================================
    // NULL / EMPTY VALUE HANDLING
    // =====================================================

    private String valueOrNA(Object value) {

        if (value == null) {
            return "N/A";
        }

        String result = value.toString().trim();

        return result.isEmpty() ? "N/A" : result;
    }

    // =====================================================
    // NORTHWEST LOGO
    // =====================================================

    private String getNorthwestLogo() {

        try (InputStream input = getClass()
                .getResourceAsStream("/static/northwest.jpeg")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Northwest logo not found. Place northwest.jpeg in src/main/resources/static/");
            }

            String base64 = Base64.getEncoder()
                    .encodeToString(input.readAllBytes());

            return "data:image/jpeg;base64," + base64;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to load Northwest logo", e);
        }
    }

    // =====================================================
    // HTML ESCAPING
    // =====================================================

    private String escape(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}

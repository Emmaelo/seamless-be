
package com.northwest.seamless.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

import org.springframework.stereotype.Component;

import com.northwest.seamless.dtos.records.AppraisalExportDto;
import com.northwest.seamless.dtos.records.BehaviourExportDto;
import com.northwest.seamless.dtos.records.ObjectiveExportDto;

@Component
public class ExportReport {

    public String generateAppraisalExport(AppraisalExportDto data) {

        StringBuilder html = new StringBuilder();

        String logo = getNorthwestLogo();

        html.append("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8" />
                    <title>Employee Appraisal Report</title>

                    <style type="text/css">

                        @page {
                            size: A4 landscape;
                            margin: 18px 25px 25px 25px;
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
                        }

                        .header td {
                            padding: 12px;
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
                            font-size: 21px;
                            font-weight: bold;
                            color: #FFFFFF;
                            margin: 6px 0;
                        }

                        .employee-meta {
                            font-size: 10px;
                            color: #E5EEE7;
                        }

                        .year-badge {
                            display: inline-block;
                            background-color: #8DBB50;
                            color: #123D25;
                            padding: 4px 9px;
                            margin-top: 7px;
                            font-weight: bold;
                        }

                        .grand-total {
                            background-color: #F1F5EF;
                            text-align: center;
                            border-left: 1px solid #DCE6DB;
                        }

                        .grand-title {
                            color: #526A58;
                            font-size: 9px;
                            font-weight: bold;
                            letter-spacing: 1px;
                            margin-bottom: 8px;
                        }

                        .grand-scores {
                            width: 100%;
                            border-collapse: collapse;
                        }

                        .grand-scores td {
                            width: 50%;
                            text-align: center;
                            vertical-align: middle;
                            padding: 5px;
                        }

                        .staff-score {
                            font-size: 23px;
                            font-weight: normal;
                            color: #64766A;
                        }

                        .reviewer-score {
                            font-size: 29px;
                            font-weight: 900;
                            color: #064B2B;
                        }

                        .score-label {
                            font-size: 8px;
                            font-weight: bold;
                            color: #64736B;
                            margin-top: 4px;
                        }

                        .report-date {
                            text-align: right;
                            color: #718076;
                            padding: 7px 0;
                            font-size: 9px;
                        }

                        .summary {
                            width: 100%;
                            border-collapse: separate;
                            border-spacing: 8px 0;
                            margin: 8px 0 14px;
                        }

                        .summary td {
                            width: 50%;
                            background-color: #F5F8F4;
                            border: 1px solid #DCE6DB;
                            border-top: 3px solid #78A94B;
                            padding: 12px;
                            vertical-align: middle;
                        }

                        .summary-title {
                            font-size: 10px;
                            font-weight: bold;
                            color: #064B2B;
                            letter-spacing: 0.5px;
                        }

                        .summary-score {
                            font-size: 23px;
                            font-weight: bold;
                            color: #064B2B;
                            margin-top: 7px;
                        }

                        .summary-caption {
                            font-size: 9px;
                            color: #718076;
                            margin-top: 3px;
                        }

                        .section-title {
                            background-color: #064B2B;
                            color: #FFFFFF;
                            padding: 9px 11px;
                            font-size: 11px;
                            font-weight: bold;
                            letter-spacing: 0.5px;
                            margin-top: 15px;
                            border-left: 4px solid #8DBB50;
                        }

                        .report-table {
                            width: 100%;
                            border-collapse: collapse;
                            margin-bottom: 9px;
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

                        .report-table td {
                            padding: 8px 7px;
                            border-bottom: 1px solid #E7ECE6;
                            color: #35443A;
                            vertical-align: middle;
                        }

                        .center {
                            text-align: center;
                        }

                        .objective-heading {
                            background-color: #F0F5EE;
                            color: #064B2B;
                            font-weight: bold;
                        }

                        .reviewer-value {
                            font-weight: bold;
                            color: #064B2B;
                        }

                        .recommendation {
                            width: 100%;
                            border-collapse: separate;
                            border-spacing: 8px 0;
                            margin-top: 8px;
                        }

                        .recommendation td {
                            width: 50%;
                            background-color: #F5F8F4;
                            border: 1px solid #DCE6DB;
                            padding: 14px;
                            text-align: center;
                            vertical-align: middle;
                        }

                        .recommendation-heading {
                            color: #64736B;
                            font-size: 9px;
                            font-weight: bold;
                            letter-spacing: 0.5px;
                        }

                        .recommendation-value {
                            display: inline-block;
                            margin-top: 9px;
                            background-color: #E2EEDB;
                            color: #064B2B;
                            border: 1px solid #B7D2A8;
                            padding: 7px 22px;
                            font-size: 12px;
                            font-weight: bold;
                        }

                        .comment-card {
                            border: 1px solid #DCE6DB;
                            border-left: 3px solid #78A94B;
                            padding: 12px;
                            margin-top: 8px;
                            background-color: #FAFCF9;
                        }

                        .comment-card strong {
                            color: #064B2B;
                            font-size: 10px;
                        }

                        .comment-card p {
                            margin: 6px 0 0;
                            color: #435248;
                            line-height: 1.5;
                            white-space: pre-wrap;
                        }

                        .footer {
                            border-top: 1px solid #DCE6DB;
                            margin-top: 18px;
                            padding-top: 7px;
                            color: #718076;
                            font-size: 8px;
                        }

                        tr {
                            page-break-inside: avoid;
                        }

                    </style>
                </head>

                <body>
                """);

        // =====================================================
        // HEADER AND GRAND TOTAL
        // =====================================================

        html.append("""
                <table class="header">
                    <tr>
                        <td class="brand-area" width="65%">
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
                .append(escape(data.employeeName()))
                .append("</div>");

        html.append("<div class='employee-meta'>")
                .append(escape(data.staffId()))
                .append(" &#160; | &#160; ")
                .append(escape(data.jobRole()))
                .append(" &#160; | &#160; ")
                .append(escape(data.department()))
                .append("</div>");

        html.append("<span class='year-badge'>")
                .append(escape(data.appraisalYear()))
                .append(" APPRAISAL</span>");

        html.append("""
                                    </td>
                                </tr>
                            </table>
                        </td>

                        <td class="grand-total" width="35%">
                            <div class="grand-title">
                                GRAND TOTAL SCORE
                            </div>

                            <table class="grand-scores">
                                <tr>
                                    <td>
                """);

        html.append("<div class='staff-score'>")
                .append(formatScore(data.staffFinalScore()))
                .append("%</div>")
                .append("<div class='score-label'>STAFF</div>");

        html.append("""
                                    </td>
                                    <td>
                """);

        html.append("<div class='reviewer-score'>")
                .append(formatScore(data.reviewerFinalScore()))
                .append("%</div>")
                .append("<div class='score-label'>REVIEWER</div>");

        html.append("""
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>
                """);

        html.append("<div class='report-date'>")
                .append(escape(data.appraisalDate()))
                .append("</div>");

        // =====================================================
        // SUMMARY
        // Staff summary scores intentionally omitted.
        // =====================================================

        html.append("""
                <table class="summary">
                    <tr>
                        <td>
                            <div class="summary-title">
                                OBJECTIVES &amp; KEY RESULTS
                            </div>
                """);

        html.append("<div class='summary-score'>")
                .append(formatScore(data.reviewerObjectiveScore()))
                .append("%</div>");

        html.append("""
                            <div class="summary-caption">
                                Reviewer result
                            </div>
                        </td>

                        <td>
                            <div class="summary-title">
                                BEHAVIOURAL &amp; CORE VALUES
                            </div>
                """);

        html.append("<div class='summary-score'>")
                .append(formatScore(data.reviewerBehaviouralScore()))
                .append("%</div>");

        html.append("""
                            <div class="summary-caption">
                                Reviewer result
                            </div>
                        </td>
                    </tr>
                </table>
                """);

        // =====================================================
        // OBJECTIVES AND KEY RESULTS
        // No objective subtotal or all-objectives rows.
        // =====================================================

        html.append("""
                <div class="section-title">
                    01 &#160; OBJECTIVES AND KEY RESULTS
                </div>

                <table class="report-table">
                    <thead>
                        <tr>
                            <th width="58%">Key Result</th>
                            <th class="center" width="14%">Weight</th>
                            <th class="center" width="14%">Staff Rating</th>
                            <th class="center" width="14%">Reviewer Rating</th>
                        </tr>
                    </thead>
                    <tbody>
                """);

        if (data.objectives() != null) {

            for (ObjectiveExportDto objective : data.objectives()) {

                html.append("<tr class='objective-heading'>")
                        .append("<td colspan='4'>")
                        .append(escape(objective.title()))
                        .append("</td></tr>");

                html.append("<tr>");

                html.append("<td>")
                        .append(escape(objective.description()))
                        .append("</td>");

                html.append("<td class='center'>")
                        .append(formatScore(objective.weight()))
                        .append("%</td>");

                html.append("<td class='center'>")
                        .append(formatRating(objective.staffRating()))
                        .append("</td>");

                html.append("<td class='center reviewer-value'>")
                        .append(formatRating(objective.reviewerRating()))
                        .append("</td>");

                html.append("</tr>");
            }
        }

        html.append("""
                    </tbody>
                </table>
                """);

        // =====================================================
        // BEHAVIOURAL / CORE VALUE ASSESSMENT
        // =====================================================

        html.append("""
                <div class="section-title">
                    02 &#160; BEHAVIOURAL / CORE VALUE ASSESSMENT
                </div>

                <table class="report-table">
                    <thead>
                        <tr>
                            <th width="38%">Core Value</th>
                            <th class="center" width="12%">Weight</th>
                            <th class="center" width="25%">Staff Assessment</th>
                            <th class="center" width="25%">Reviewer Assessment</th>
                        </tr>
                    </thead>
                    <tbody>
                """);

        if (data.behaviours() != null) {

            for (BehaviourExportDto behaviour : data.behaviours()) {

                html.append("<tr>");

                html.append("<td>")
                        .append(escape(behaviour.coreValue()))
                        .append("</td>");

                html.append("<td class='center'>")
                        .append(formatScore(behaviour.weight()))
                        .append("%</td>");

                html.append("<td class='center'>")
                        .append(escape(behaviourRatingText(
                                behaviour.coreValue(),
                                behaviour.staffRating())))
                        .append("</td>");

                html.append("<td class='center reviewer-value'>")
                        .append(escape(behaviourRatingText(
                                behaviour.coreValue(),
                                behaviour.reviewerRating())))
                        .append("</td>");

                html.append("</tr>");
            }
        }

        html.append("""
                    </tbody>
                </table>
                """);

        // =====================================================
        // RECOMMENDATIONS
        // =====================================================

        html.append("""
                <div class="section-title">
                    03 &#160; RECOMMENDATIONS
                </div>

                <table class="recommendation">
                    <tr>
                        <td>
                            <div class="recommendation-heading">
                                LINE MANAGER'S RECOMMENDATION
                            </div>
                            <span class="recommendation-value">
                """);

        html.append(escape(data.lineManagerRecommendation()));

        html.append("""
                    <div style="margin-top: 10px; font-size: 9px; color: #526A58; font-weight: bold;">
                """);

        html.append("Recommended by: ")
                .append(escape(data.reviewerName()));

        html.append("</div>");

        html.append("""
                            </span>
                        </td>

                        <td>
                            <div class="recommendation-heading">
                                COUNTERSIGNING OFFICER'S RECOMMENDATION
                            </div>
                            <span class="recommendation-value">
                """);

        html.append(escape(data.counterSignerRecommendation()));

        html.append("""
                    <div style="margin-top: 10px; font-size: 9px; color: #526A58; font-weight: bold;">
                """);

        html.append("Recommended by: ")
                .append(escape(data.counterSignerName()));

        html.append("</div>");

        html.append("""
                            </span>
                        </td>
                    </tr>
                </table>
                """);

        // =====================================================
        // COMMENTS
        // =====================================================

        html.append("""
                <div class="section-title">
                    04 &#160; MANAGEMENT COMMENTS
                </div>
                """);

        if (hasText(data.lineManagerComment())) {

            html.append("""
                    <div class="comment-card">
                        <strong>LINE MANAGER'S COMMENT</strong>
                        <p>
                    """);

            html.append(escape(data.lineManagerComment()));

            html.append("</p></div>");
        }

        if (hasText(data.counterSignerComment())) {

            html.append("""
                    <div class="comment-card">
                        <strong>COUNTERSIGNING OFFICER'S COMMENT</strong>
                        <p>
                    """);

            html.append(escape(data.counterSignerComment()));

            html.append("</p></div>");
        }

        // =====================================================
        // FOOTER
        // =====================================================

        html.append("""
                <div class="footer">
                    NORTHWEST PETROLEUM &amp; GAS COMPANY LIMITED
                    &#160; | &#160;
                    CONFIDENTIAL EMPLOYEE APPRAISAL REPORT
                </div>

                </body>
                </html>
                """);

        return html.toString();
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
    // BEHAVIOURAL RATING CONVERSION
    // =====================================================

    private String behaviourRatingText(String coreValue, Integer rating) {

        if (rating == null) {
            return "Not rated";
        }

        // Integrity uses a 1-2 scale.
        if ("Integrity".equalsIgnoreCase(coreValue)) {
            return switch (rating) {
                case 1 -> "Low/Zero Integrity";
                case 2 -> "Exhibit Integrity";
                default -> "Invalid Rating";
            };
        }

        // Other behavioural values use a 1-5 scale.
        return switch (rating) {
            case 1 -> "Poor";
            case 2 -> "Needs Improvement";
            case 3 -> "Meets Expectations";
            case 4 -> "Exceeds Expectations";
            case 5 -> "Outstanding";
            default -> "Invalid Rating";
        };
    }

    // =====================================================
    // FORMATTERS
    // =====================================================

    private String formatRating(Integer rating) {
        return rating == null ? "Not rated" : rating.toString();
    }

    private String formatScore(Number score) {
        return score == null ? "0" : score.toString();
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

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}

// package com.northwest.seamless.utils;

// import org.springframework.stereotype.Component;

// import com.northwest.seamless.dtos.records.AppraisalExportDto;
// import com.northwest.seamless.dtos.records.BehaviourExportDto;
// import com.northwest.seamless.dtos.records.ObjectiveExportDto;

// @Component
// public class ExportReport {

// public String generateAppraisalExport(AppraisalExportDto data) {

// StringBuilder html = new StringBuilder();

// html.append("""
// <!DOCTYPE html>
// <html>
// <head>
// <meta charset="UTF-8" />
// <title>Employee Appraisal Report</title>

// <style>
// * {
// box-sizing: border-box;
// }

// body {
// font-family: Arial, sans-serif;
// margin: 0;
// padding: 0;
// color: #174e78;
// font-size: 11px;
// }

// .header {
// display: flex;
// justify-content: space-between;
// align-items: stretch;
// background: #105a32;
// color: white;
// border-bottom: 5px solid #8dc63f;
// }

// .employee-info {
// padding: 15px;
// }

// .employee-info h1 {
// margin: 0 0 5px;
// font-size: 22px;
// }

// .employee-info p {
// margin: 3px 0;
// font-size: 11px;
// }

// .year-badge {
// display: inline-block;
// background: #8dc63f;
// color: #102f1d;
// padding: 3px 9px;
// margin-top: 5px;
// font-weight: bold;
// }

// .grand-total {
// background: #ffc000;
// color: #102f1d;
// min-width: 280px;
// padding: 12px 20px;
// text-align: center;
// }

// .grand-title {
// font-weight: bold;
// letter-spacing: 1px;
// margin-bottom: 5px;
// }

// .grand-scores {
// display: flex;
// justify-content: space-around;
// gap: 25px;
// }

// .grand-score {
// text-align: center;
// }

// .grand-score .staff {
// font-size: 26px;
// font-weight: 500;
// }

// .grand-score .reviewer {
// font-size: 29px;
// font-weight: 900;
// }

// .grand-score small {
// display: block;
// font-weight: bold;
// margin-top: 3px;
// }

// .report-date {
// text-align: right;
// padding: 5px 10px;
// color: #718096;
// }

// .summary {
// display: flex;
// gap: 8px;
// margin: 10px 0 14px;
// }

// .summary-card {
// flex: 1;
// border: 1px solid #c8dfd0;
// border-top: 4px solid #ffc000;
// background: #f5faf6;
// padding: 10px;
// }

// .summary-card h3 {
// margin: 0 0 8px;
// font-size: 11px;
// color: #105a32;
// text-transform: uppercase;
// }

// .summary-card .score {
// font-size: 21px;
// font-weight: bold;
// color: #105a32;
// }

// .summary-card small {
// color: #718096;
// }

// .section-title {
// background: #105a32;
// color: white;
// padding: 7px 10px;
// font-size: 13px;
// font-weight: bold;
// margin-top: 14px;
// border-left: 3px solid #ffc000;
// }

// table {
// width: 100%;
// border-collapse: collapse;
// margin-bottom: 8px;
// }

// th {
// background: #f1f4f2;
// color: #174e78;
// text-align: left;
// padding: 8px 5px;
// border-bottom: 1px solid #d6e0da;
// font-size: 10px;
// text-transform: uppercase;
// }

// td {
// padding: 8px 5px;
// border-bottom: 1px solid #e2e8e5;
// color: #174e78;
// vertical-align: middle;
// }

// .center {
// text-align: center;
// }

// .objective-heading {
// background: #e7f2e9;
// font-weight: bold;
// color: #105a32;
// }

// .total-row {
// background: #fff2c2;
// font-weight: bold;
// }

// .reviewer-value {
// font-weight: 900;
// color: #105a32;
// }

// .recommendation {
// display: flex;
// gap: 8px;
// margin-top: 8px;
// }

// .recommendation-card {
// flex: 1;
// text-align: center;
// padding: 12px;
// border: 1px solid #c8dfd0;
// background: #f5faf6;
// }

// .recommendation-card h4 {
// margin: 0 0 8px;
// font-size: 10px;
// text-transform: uppercase;
// }

// .recommendation-value {
// display: inline-block;
// background: #ffc000;
// color: #102f1d;
// padding: 5px 20px;
// font-size: 13px;
// font-weight: bold;
// }

// .comment-card {
// border: 1px solid #d6e0da;
// padding: 10px;
// margin-top: 8px;
// }

// .comment-card strong {
// color: #105a32;
// }

// .comment-card p {
// margin: 5px 0;
// white-space: pre-wrap;
// }

// @media print {
// body {
// -webkit-print-color-adjust: exact;
// print-color-adjust: exact;
// }

// .section-title,
// .header,
// .grand-total,
// .summary-card,
// .total-row,
// .objective-heading,
// .recommendation-value {
// -webkit-print-color-adjust: exact;
// print-color-adjust: exact;
// }

// table {
// page-break-inside: auto;
// }

// tr {
// page-break-inside: avoid;
// }
// }
// </style>
// </head>

// <body>
// """);

// // =====================================================
// // HEADER AND GRAND TOTAL
// // =====================================================

// html.append("""
// <div class="header">
// <div class="employee-info">
// """);

// html.append("<h1>")
// .append(escape(data.employeeName()))
// .append("</h1>");

// html.append("<p>")
// .append(escape(data.staffId()))
// .append(" | ")
// .append(escape(data.jobRole()))
// .append(" | ")
// .append(escape(data.department()))
// .append("</p>");

// html.append("<span class='year-badge'>")
// .append(escape(data.appraisalYear()))
// .append(" Appraisal")
// .append("</span>");

// html.append("""
// </div>

// <div class="grand-total">
// <div class="grand-title">GRAND TOTAL SCORE</div>
// <div class="grand-scores">
// <div class="grand-score">
// """);

// html.append("<div class='staff'>")
// .append(data.staffFinalScore())
// .append("%</div>")
// .append("<small>STAFF</small>");

// html.append("""
// </div>
// <div class="grand-score">
// """);

// html.append("<div class='reviewer'>")
// .append(data.reviewerFinalScore())
// .append("%</div>")
// .append("<small>REVIEWER</small>");

// html.append("""
// </div>
// </div>
// </div>
// </div>
// """);

// html.append("<div class='report-date'>")
// .append(escape(data.appraisalDate()))
// .append("</div>");

// // =====================================================
// // SUMMARY
// // Staff scores intentionally omitted from these cards.
// // =====================================================

// html.append("""
// <div class="summary">

// <div class="summary-card">
// <h3>Objectives and Key Results</h3>
// <div class="score">
// """);

// html.append(data.reviewerObjectiveScore())
// .append("%</div><small>Reviewer</small>");

// html.append("""
// </div>

// <div class="summary-card">
// <h3>Behavioural / Core Values</h3>
// <div class="score">
// """);

// html.append(data.reviewerBehaviouralScore())
// .append("%</div><small>Reviewer</small>");

// html.append("""
// </div>
// </div>
// """);

// // =====================================================
// // OBJECTIVES AND KEY RESULTS
// // =====================================================

// html.append("""
// <div class="section-title">
// OBJECTIVES AND KEY RESULTS
// </div>
// <table>
// <thead>
// <tr>
// <th>Key Result</th>
// <th class="center">Weight</th>
// <th class="center">Staff Rating</th>
// <th class="center">Reviewer Rating</th>
// </tr>
// </thead>
// <tbody>
// """);

// if (data.objectives() != null) {

// for (ObjectiveExportDto objective : data.objectives()) {

// html.append("<tr class='objective-heading'>")
// .append("<td colspan='4'>")
// .append(escape(objective.title()))
// .append("</td></tr>");

// html.append("<tr>");

// html.append("<td>")
// .append(escape(objective.description()))
// .append("</td>");

// html.append("<td class='center'>")
// .append(objective.weight())
// .append("%</td>");

// html.append("<td class='center'>")
// .append(formatRating(objective.staffRating()))
// .append("</td>");

// html.append("<td class='center reviewer-value'>")
// .append(formatRating(objective.reviewerRating()))
// .append("</td>");

// html.append("</tr>");

// }
// }

// html.append("""
// </tbody>
// </table>
// """);

// // =====================================================
// // BEHAVIOURAL / CORE VALUE ASSESSMENT
// // =====================================================

// html.append("""
// <div class="section-title">
// BEHAVIOURAL / CORE VALUE ASSESSMENT
// </div>

// <table>
// <thead>
// <tr>
// <th>Core Value</th>
// <th class="center">Weight</th>
// <th class="center">Staff Assessment</th>
// <th class="center">Reviewer Assessment</th>
// </tr>
// </thead>
// <tbody>
// """);

// if (data.behaviours() != null) {

// for (BehaviourExportDto behaviour : data.behaviours()) {

// html.append("<tr>");

// html.append("<td>")
// .append(escape(behaviour.coreValue()))
// .append("</td>");

// html.append("<td class='center'>")
// .append(behaviour.weight())
// .append("%</td>");

// html.append("<td class='center'>")
// .append(escape(behaviourRatingText(
// behaviour.coreValue(),
// behaviour.staffRating())))
// .append("</td>");

// html.append("<td class='center reviewer-value'>")
// .append(escape(behaviourRatingText(
// behaviour.coreValue(),
// behaviour.reviewerRating())))
// .append("</td>");

// html.append("</tr>");
// }
// }

// html.append("""
// </tbody>
// </table>
// """);

// // =====================================================
// // RECOMMENDATIONS
// // =====================================================

// html.append("""
// <div class="section-title">
// RECOMMENDATION
// </div>

// <div class="recommendation">

// <div class="recommendation-card">
// <h4>Line Manager's Recommendation</h4>
// <span class="recommendation-value">
// """);

// html.append(escape(data.lineManagerRecommendation()));

// html.append("""
// </span>
// </div>

// <div class="recommendation-card">
// <h4>Countersigning Officer's Recommendation</h4>
// <span class="recommendation-value">
// """);

// html.append(escape(data.counterSignerRecommendation()));

// html.append("""
// </span>
// </div>

// </div>
// """);

// // =====================================================
// // COMMENTS
// // =====================================================

// html.append("""
// <div class="section-title">
// COMMENTS
// </div>
// """);

// if (hasText(data.lineManagerComment())) {

// html.append("""
// <div class="comment-card">
// <strong>Line Manager's Comment</strong>
// <p>
// """);

// html.append(escape(data.lineManagerComment()));

// html.append("</p></div>");
// }

// if (hasText(data.counterSignerComment())) {

// html.append("""
// <div class="comment-card">
// <strong>Countersigning Officer's Comment</strong>
// <p>
// """);

// html.append(escape(data.counterSignerComment()));

// html.append("</p></div>");
// }

// html.append("""
// </body>
// </html>
// """);

// return html.toString();
// }

// private String behaviourRatingText(String coreValue, Integer rating) {

// if (rating == null) {
// return "Not rated";
// }

// // Integrity uses a 1-2 scale.
// if ("Integrity".equalsIgnoreCase(coreValue)) {
// return switch (rating) {
// case 1 -> "Low/Zero Integrity";
// case 2 -> "Exhibit Integrity";
// default -> "Invalid Rating";
// };
// }

// // Other behavioural values use a 1-5 scale.
// return switch (rating) {
// case 1 -> "Poor";
// case 2 -> "Needs Improvement";
// case 3 -> "Meets Expectations";
// case 4 -> "Exceeds Expectations";
// case 5 -> "Outstanding";
// default -> "Invalid Rating";
// };
// }

// private String formatRating(Integer rating) {
// return rating == null ? "Not rated" : rating.toString();
// }

// private String escape(String value) {

// if (value == null) {
// return "";
// }

// return value
// .replace("&", "&amp;")
// .replace("<", "&lt;")
// .replace(">", "&gt;")
// .replace("\"", "&quot;")
// .replace("'", "&#39;");
// }

// private boolean hasText(String value) {
// return value != null && !value.isBlank();
// }

// }

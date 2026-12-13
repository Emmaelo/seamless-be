package com.northwest.seamless.utils;

import org.springframework.stereotype.Service;

@Service
public class Utils {

    public static double calculatescore(int rating, int weight, int maximunRating) {

        double objectiveScore = (rating * weight) / maximunRating;

        return objectiveScore;
    }

    public static int calculateFinalScore(double objectiveScore, double behaviouralScore) {

        double score = (objectiveScore * 0.70) + (behaviouralScore * 0.30);

        return (int) Math.round(score);

    }

    public String buildAppraisalNotificationEmail(
            String employeeName,
            String appraisalYear,
            String startDate,
            String endDate) {
        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8"/>
                </head>
                <body style="margin:0; padding:0; background-color:#f5f7f5;
                             font-family:Arial,sans-serif; color:#26352c;">

                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="padding:30px 10px;">
                        <tr>
                            <td align="center">
                                <table width="600" cellpadding="0" cellspacing="0"
                                       style="max-width:600px; background:#ffffff;
                                              border:1px solid #e1e8e1; border-radius:8px;">

                                    <tr>
                                        <td style="background:#064b2b; padding:25px;
                                                   text-align:center;">
                                            <h2 style="margin:0; color:#ffffff;">
                                                Annual Performance Appraisal
                                            </h2>
                                        </td>
                                    </tr>

                                    <tr>
                                        <td style="padding:30px;">

                                            <p>Dear <strong>%s</strong>,</p>

                                            <p style="font-size:14px; line-height:1.7;">
                                                We are pleased to inform you that the
                                                <strong>%s Performance Appraisal Period</strong>
                                                is now open.
                                            </p>

                                            <p style="font-size:14px; line-height:1.7;">
                                                All employees are required to log in to the
                                                HR platform,
                                                and create their performance objectives for
                                                the appraisal year.
                                            </p>

                                            <table width="100%%" cellpadding="12" cellspacing="0"
                                                   style="background:#f5f8f4;
                                                          border:1px solid #dce6db;
                                                          margin:20px 0;">
                                                <tr>
                                                    <td>
                                                        <strong style="color:#064b2b;">
                                                            Appraisal Period
                                                        </strong><br><br>
                                                        Start Date: <strong>%s</strong><br>
                                                        End Date: <strong>%s</strong>
                                                    </td>
                                                </tr>
                                            </table>

                                            <h3 style="color:#064b2b;">
                                                What You Need to Do
                                            </h3>

                                            <ol style="font-size:14px; line-height:1.8;">
                                                <li>Click the link below to access the HR platform.</li>
                                                <li>Log in using your registered email address and default password.</li>
                                                <li>If you have not changed your default password, change it immediately after logging in.</li>
                                                <li>Navigate to the appraisal section and create your performance objectives for the appraisal year.</li>
                                            </ol>

                                            <p style="text-align:center; margin:30px 0;">
                                                <a href="http://109.169.5.205:8050/hr"
                                                   style="background:#064b2b; color:#ffffff;
                                                          text-decoration:none; padding:13px 30px;
                                                          border-radius:5px; font-size:14px;
                                                          font-weight:bold; display:inline-block;">
                                                    Login to HR Platform
                                                </a>
                                            </p>

                                            <p style="font-size:14px; line-height:1.7;">
                                                For your account security, please change your
                                                default password immediately after your first
                                                login if you have not already done so.
                                            </p>

                                            <p style="font-size:14px; line-height:1.7;">
                                                Please ensure that you create and submit your
                                                objectives within the stated appraisal period.
                                                Timely completion is important to ensure that
                                                your performance review proceeds as scheduled.
                                            </p>

                                            <p style="font-size:14px; line-height:1.7;">
                                                For assistance or clarification, please contact
                                                the Human Resources Department.
                                            </p>

                                            <p>
                                                Best regards,<br>
                                                <strong>Human Resources Department</strong><br>
                                                Northwest Petroleum & Gas Company Limited
                                            </p>

                                        </td>
                                    </tr>

                                    <tr>
                                        <td style="background:#f5f8f4; padding:15px;
                                                   text-align:center; font-size:11px;
                                                   color:#68776b;">
                                            This is an automated notification from the
                                            HR Management System. Please do not reply.
                                        </td>
                                    </tr>

                                </table>
                            </td>
                        </tr>
                    </table>

                </body>
                </html>
                """
                .formatted(
                        escapeHtml(employeeName),
                        escapeHtml(appraisalYear),
                        escapeHtml(startDate),
                        escapeHtml(endDate));
    }

    public String buildObjectiveReminderEmail(
            String employeeName,
            String appraisalYear,
            String submissionDeadline) {

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8"/>
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>

                <body style="margin:0; padding:0; background-color:#f5f7f5;
                             font-family:Arial,sans-serif; color:#26352c;">

                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="padding:30px 10px;">
                        <tr>
                            <td align="center">

                                <table width="600" cellpadding="0" cellspacing="0"
                                       style="max-width:600px; background:#ffffff;
                                              border:1px solid #e1e8e1; border-radius:8px;">

                                    <tr>
                                        <td style="background:#064b2b; padding:25px;
                                                   text-align:center;">
                                            <h2 style="margin:0; color:#ffffff;">
                                                Performance Objectives Reminder
                                            </h2>
                                        </td>
                                    </tr>

                                    <tr>
                                        <td style="padding:30px;">

                                            <p style="font-size:14px;">
                                                Dear <strong>%s</strong>,
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                This is a reminder that the
                                                <strong>%s Performance Appraisal</strong>
                                                process is currently ongoing.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                You are required to complete your performance
                                                objectives for the appraisal year and submit
                                                them through the HR Management System for your
                                                supervisor's review and approval.
                                            </p>

                                            <table width="100%%" cellpadding="15" cellspacing="0"
                                                   style="background:#f5f8f4;
                                                          border:1px solid #dce6db;
                                                          margin:20px 0;">
                                                <tr>
                                                    <td>
                                                        <strong style="color:#064b2b;">
                                                            Action Required
                                                        </strong>

                                                        <p style="font-size:14px; line-height:1.8;
                                                                  margin-bottom:0;">
                                                            1. Log in to the HR Management System.<br>
                                                            2. Navigate to the Performance Appraisal section.<br>
                                                            3. Create and review your performance objectives.<br>
                                                            4. Submit your objectives for supervisor approval.
                                                        </p>
                                                    </td>
                                                </tr>
                                            </table>

                                            <p style="font-size:14px; line-height:1.8;">
                                                Please ensure that your objectives are properly
                                                defined and submitted for approval before the
                                                stated deadline.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                <strong>Submission Deadline:</strong>
                                                <span style="color:#b45309;">%s</span>
                                            </p>

                                            <p style="text-align:center; margin:30px 0;">
                                                <a href="http://109.169.5.205:8050/hr"
                                                   style="background:#064b2b; color:#ffffff;
                                                          text-decoration:none; padding:14px 30px;
                                                          border-radius:5px; font-size:14px;
                                                          font-weight:bold; display:inline-block;">
                                                    Login to HR Platform
                                                </a>
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                Kindly treat this reminder as important and
                                                ensure that your objectives are submitted
                                                within the stipulated timeline to allow your
                                                supervisor sufficient time to review and approve them.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                If you have already completed and submitted
                                                your objectives, please disregard this reminder.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                Best regards,<br>
                                                <strong>Human Resources Department</strong><br>
                                                Northwest Petroleum & Gas Company Limited
                                            </p>

                                        </td>
                                    </tr>

                                    <tr>
                                        <td style="background:#f5f8f4; padding:15px;
                                                   text-align:center; font-size:11px;
                                                   color:#68776b;">
                                            This is an official notification from the
                                            HR Management System. Please do not reply to this email.
                                        </td>
                                    </tr>

                                </table>

                            </td>
                        </tr>
                    </table>

                </body>
                </html>
                """.formatted(
                escapeHtml(employeeName),
                escapeHtml(appraisalYear),
                escapeHtml(submissionDeadline));
    }

    public String buildSelfAppraisalReminderEmail(
            String employeeName,
            String appraisalYear,
            String submissionDeadline) {

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8"/>
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>

                <body style="margin:0; padding:0; background-color:#f5f7f5;
                             font-family:Arial,sans-serif; color:#26352c;">

                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="padding:30px 10px;">
                        <tr>
                            <td align="center">

                                <table width="600" cellpadding="0" cellspacing="0"
                                       style="max-width:600px; background:#ffffff;
                                              border:1px solid #e1e8e1; border-radius:8px;">

                                    <tr>
                                        <td style="background:#064b2b; padding:25px;
                                                   text-align:center;">
                                            <h2 style="margin:0; color:#ffffff;">
                                                Self-Appraisal Reminder
                                            </h2>
                                        </td>
                                    </tr>

                                    <tr>
                                        <td style="padding:30px;">

                                            <p style="font-size:14px;">
                                                Dear <strong>%s</strong>,
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                This is a reminder that the
                                                <strong>%s Performance Appraisal</strong>
                                                process is ongoing, and you are required
                                                to complete your self-appraisal.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                The self-appraisal exercise provides you
                                                with an opportunity to assess your
                                                performance, evaluate your achievements,
                                                and provide feedback on your performance
                                                during the appraisal period.
                                            </p>

                                            <table width="100%%" cellpadding="15" cellspacing="0"
                                                   style="background:#f5f8f4;
                                                          border:1px solid #dce6db;
                                                          margin:20px 0;">
                                                <tr>
                                                    <td>
                                                        <strong style="color:#064b2b;">
                                                            Action Required
                                                        </strong>

                                                        <p style="font-size:14px; line-height:1.8;
                                                                  margin-bottom:0;">
                                                            1. Log in to the HR Management System.<br>
                                                            2. Navigate to the Performance Appraisal section.<br>
                                                            3. Review your approved performance objectives.<br>
                                                            4. Complete your self-appraisal by rating
                                                               your objectives and behavioural competencies.<br>
                                                            5. Review your entries and submit your
                                                               self-appraisal.
                                                        </p>
                                                    </td>
                                                </tr>
                                            </table>

                                            <p style="font-size:14px; line-height:1.8;">
                                                <strong>Submission Deadline:</strong>
                                                <span style="color:#b45309; font-weight:bold;">
                                                    %s
                                                </span>
                                            </p>

                                            <table width="100%%" cellpadding="15" cellspacing="0"
                                                   style="background:#fff4f0;
                                                          border:1px solid #f2c9bc;
                                                          margin:20px 0;">
                                                <tr>
                                                    <td>
                                                        <strong style="color:#b42318;">
                                                            Important: Strict Deadline
                                                        </strong>

                                                        <p style="font-size:13px; line-height:1.8;
                                                                  margin-bottom:0; color:#7a271a;">
                                                            Please be advised that the self-appraisal
                                                            submission window will automatically close
                                                            after the stated deadline. Once the deadline
                                                            has elapsed, you will no longer be able to
                                                            complete or submit your self-appraisal through
                                                            the HR Management System.
                                                        </p>
                                                    </td>
                                                </tr>
                                            </table>

                                            <p style="text-align:center; margin:30px 0;">
                                                <a href="http://109.169.5.205:8050/hr"
                                                   style="background:#064b2b; color:#ffffff;
                                                          text-decoration:none; padding:14px 30px;
                                                          border-radius:5px; font-size:14px;
                                                          font-weight:bold; display:inline-block;">
                                                    Complete Self-Appraisal
                                                </a>
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                Kindly do not wait until the last day to
                                                complete this exercise. We encourage you to
                                                complete and submit your self-appraisal as
                                                soon as possible to avoid missing the deadline.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                If you have already completed and submitted
                                                your self-appraisal, please disregard this reminder.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                For assistance or clarification, please contact
                                                the Human Resources Department.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                Best regards,<br>
                                                <strong>Human Resources Department</strong><br>
                                                Northwest Petroleum & Gas Company Limited
                                            </p>

                                        </td>
                                    </tr>

                                    <tr>
                                        <td style="background:#f5f8f4; padding:15px;
                                                   text-align:center; font-size:11px;
                                                   color:#68776b;">
                                            This is an official notification from the
                                            HR Management System. Please do not reply to this email.
                                        </td>
                                    </tr>

                                </table>

                            </td>
                        </tr>
                    </table>

                </body>
                </html>
                """.formatted(
                escapeHtml(employeeName),
                escapeHtml(appraisalYear),
                escapeHtml(submissionDeadline));
    }

    public String buildReminderEmailToSupervisors(
            String employeeName,
            String appraisalYear,
            String submissionDeadline) {

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8"/>
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                </head>

                <body style="margin:0; padding:0; background-color:#f5f7f5;
                             font-family:Arial,sans-serif; color:#26352c;">

                    <table width="100%%" cellpadding="0" cellspacing="0"
                           style="padding:30px 10px;">
                        <tr>
                            <td align="center">

                                <table width="600" cellpadding="0" cellspacing="0"
                                       style="max-width:600px; background:#ffffff;
                                              border:1px solid #e1e8e1; border-radius:8px;">

                                    <tr>
                                        <td style="background:#064b2b; padding:25px;
                                                   text-align:center;">
                                            <h2 style="margin:0; color:#ffffff;">
                                                Staff Performance Appraisal Reminder
                                            </h2>
                                        </td>
                                    </tr>

                                    <tr>
                                        <td style="padding:30px;">

                                            <p style="font-size:14px;">
                                                Dear <strong>%s</strong>,
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                This is a reminder that the
                                                <strong>%s Performance Appraisal</strong>
                                                process is ongoing.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                You are kindly reminded to complete the
                                                appraisal of all staff members assigned
                                                to you within the HR Management System.
                                                Please ensure that all pending appraisals
                                                are attended to and submitted before the
                                                stipulated deadline.
                                            </p>

                                            <table width="100%%" cellpadding="15" cellspacing="0"
                                                   style="background:#f5f8f4;
                                                          border:1px solid #dce6db;
                                                          margin:20px 0;">
                                                <tr>
                                                    <td>
                                                        <strong style="color:#064b2b;">
                                                            Action Required
                                                        </strong>

                                                        <p style="font-size:14px; line-height:1.8;
                                                                  margin-bottom:0;">
                                                            1. Log in to the HR Management System.<br>
                                                            2. Navigate to the header section and select supervisor.<br>
                                                            3. Attend to all staff appraisals
                                                               pending your attention.<br>
                                                            4. Complete and submit all appraisals
                                                               before the deadline.
                                                        </p>
                                                    </td>
                                                </tr>
                                            </table>

                                            <p style="font-size:14px; line-height:1.8;">
                                                <strong>Appraisal Year:</strong> %s<br>
                                                <strong>Submission Deadline:</strong>
                                                <span style="color:#b45309; font-weight:bold;">
                                                    %s
                                                </span>
                                            </p>

                                            <table width="100%%" cellpadding="15" cellspacing="0"
                                                   style="background:#fff4f0;
                                                          border:1px solid #f2c9bc;
                                                          margin:20px 0;">
                                                <tr>
                                                    <td>
                                                        <strong style="color:#b42318;">
                                                            Important: Strict Deadline
                                                        </strong>

                                                        <p style="font-size:13px; line-height:1.8;
                                                                  margin-bottom:0; color:#7a271a;">
                                                            Please note that the appraisal
                                                            submission window will close
                                                            after the stated deadline.
                                                            Once the deadline has elapsed,
                                                            you will no longer be able to
                                                            complete or submit pending
                                                            appraisals through the HR
                                                            Management System.
                                                        </p>
                                                    </td>
                                                </tr>
                                            </table>

                                            <p style="text-align:center; margin:30px 0;">
                                                <a href="http://109.169.5.205:8050/hr"
                                                   style="background:#064b2b; color:#ffffff;
                                                          text-decoration:none; padding:14px 30px;
                                                          border-radius:5px; font-size:14px;
                                                          font-weight:bold; display:inline-block;">
                                                    Login to HR Platform
                                                </a>
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                Kindly prioritise this exercise and ensure
                                                that all assigned staff appraisals are
                                                completed within the approved timeline.
                                                Your timely attention is essential to the
                                                successful completion of the appraisal process.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                If you have already completed all your
                                                assigned appraisals, please disregard
                                                this reminder.
                                            </p>

                                            <p style="font-size:14px; line-height:1.8;">
                                                Best regards,<br>
                                                <strong>Human Resources Department</strong><br>
                                                Northwest Petroleum & Gas Company Limited
                                            </p>

                                        </td>
                                    </tr>

                                    <tr>
                                        <td style="background:#f5f8f4; padding:15px;
                                                   text-align:center; font-size:11px;
                                                   color:#68776b;">
                                            This is an official notification from the
                                            HR Management System. Please do not reply.
                                        </td>
                                    </tr>

                                </table>
                            </td>
                        </tr>
                    </table>

                </body>
                </html>
                """.formatted(
                escapeHtml(employeeName),
                escapeHtml(appraisalYear),
                escapeHtml(appraisalYear),
                escapeHtml(submissionDeadline));
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

}

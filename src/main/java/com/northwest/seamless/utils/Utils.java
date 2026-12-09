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

        public  String buildAppraisalNotificationEmail(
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
                                                                HR platform, review their appraisal information,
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

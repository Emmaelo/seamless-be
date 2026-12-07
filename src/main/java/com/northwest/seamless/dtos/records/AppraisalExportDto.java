package com.northwest.seamless.dtos.records;

import java.util.List;

import lombok.Builder;

@Builder
public record AppraisalExportDto(
                String employeeName,
                String staffId,
                String jobRole,
                String department,
                String appraisalYear,
                String appraisalDate,

                int staffFinalScore,
                int reviewerFinalScore,

                int reviewerObjectiveScore,
                int reviewerBehaviouralScore,

                List<ObjectiveExportDto> objectives,
                List<BehaviourExportDto> behaviours,

                String lineManagerRecommendation,
                String counterSignerRecommendation,

                String lineManagerComment,
                String counterSignerComment,

                String reviewerName,

                String counterSignerName) {

}

package com.northwest.seamless.utils;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.northwest.seamless.dtos.request.LeaveFilterRequest;
import com.northwest.seamless.entity.leave.LeaveEntity;

import jakarta.persistence.criteria.Predicate;

public class LeaveSpecification {

    public static Specification<LeaveEntity> filter(LeaveFilterRequest request) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Only restrict to approved records when downloading.
            if (request.isDownload()) {
                predicates.add(
                        cb.isTrue(root.get("approved")));
            }

            if (request.getLeaveName() != null &&
                    !request.getLeaveName().trim().isEmpty()) {

                predicates.add(
                        cb.equal(root.get("leaveName"), request.getLeaveName()));
            }

            if (request.getStartDate() != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("startDate"),
                                request.getStartDate()));
            }

            if (request.getEndDate() != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("startDate"),
                                request.getEndDate()));
            }

            if (request.getYear() != null &&
                    !request.getYear().trim().isEmpty()) {

                predicates.add(
                        cb.equal(root.get("year"), request.getYear()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}

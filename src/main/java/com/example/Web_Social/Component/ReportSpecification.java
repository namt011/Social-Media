package com.example.Web_Social.Component;

import com.example.Web_Social.Entity.Comments;
import com.example.Web_Social.Entity.Group;
import com.example.Web_Social.Entity.Posts;
import com.example.Web_Social.Entity.Report;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ReportSpecification {
    public static Specification<Report> withFilters(
            Report.ReportStatus status,
            Report.ReportType type,
            Long userId
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Filter by status
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            // Filter by type
            if (type != null) {
                predicates.add(criteriaBuilder.equal(root.get("reportType"), type));
            }

            // Filter by userId
            if (userId != null) {
                List<Predicate> userPredicates = new ArrayList<>();

                // Reported user directly
                userPredicates.add(
                        criteriaBuilder.and(
                                criteriaBuilder.isNotNull(root.get("reportedUser")),
                                criteriaBuilder.equal(root.get("reportedUser").get("userID"), userId)
                        )
                );

                // Post owner (LEFT JOIN)
                Join<Report, Posts> postJoin = root.join("reportedPost", JoinType.LEFT);
                userPredicates.add(
                        criteriaBuilder.and(
                                criteriaBuilder.isNotNull(root.get("reportedPost")),
                                criteriaBuilder.equal(postJoin.get("user").get("userID"), userId)
                        )
                );

                // Comment owner (LEFT JOIN)
                Join<Report, Comments> commentJoin = root.join("reportedComment", JoinType.LEFT);
                userPredicates.add(
                        criteriaBuilder.and(
                                criteriaBuilder.isNotNull(root.get("reportedComment")),
                                criteriaBuilder.equal(commentJoin.get("user").get("userID"), userId)
                        )
                );

                // Group owner (LEFT JOIN)
                Join<Report, Group> groupJoin = root.join("reportedGroup", JoinType.LEFT);
                userPredicates.add(
                        criteriaBuilder.and(
                                criteriaBuilder.isNotNull(root.get("reportedGroup")),
                                criteriaBuilder.equal(groupJoin.get("owner").get("userID"), userId)
                        )
                );

                predicates.add(criteriaBuilder.or(userPredicates.toArray(new Predicate[0])));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}

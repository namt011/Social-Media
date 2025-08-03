package com.example.Web_Social.Component;

import com.example.Web_Social.Entity.Friendship;
import com.example.Web_Social.Entity.Posts;
import com.example.Web_Social.Entity.Reacts;
import com.example.Web_Social.Entity.Comments;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PostsSpecification {
    public static Specification<Posts> findRecommendedPosts(Set<String> subjects, Long currentUserId) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Privacy filter: only public and friends posts
            List<Predicate> privacyPredicates = new ArrayList<>();

            // Always include public posts
            privacyPredicates.add(criteriaBuilder.equal(root.get("privacy"), "public"));

            // Include friends posts only if user is friend with post author
            if (currentUserId != null) {
                // Create subquery to check friendship
                Subquery<Long> friendshipSubquery = query.subquery(Long.class);
                Root<Friendship> friendRoot = friendshipSubquery.from(Friendship.class);

                friendshipSubquery.select(criteriaBuilder.count(friendRoot))
                        .where(
                                criteriaBuilder.and(
                                        criteriaBuilder.equal(root.get("privacy"), "friends"),
                                        criteriaBuilder.or(
                                                // Case 1: currentUser is requester and post author is receiver
                                                criteriaBuilder.and(
                                                        criteriaBuilder.equal(friendRoot.get("sender").get("userID"), currentUserId),
                                                        criteriaBuilder.equal(friendRoot.get("receiver").get("userID"), root.get("user").get("userID")),
                                                        criteriaBuilder.equal(friendRoot.get("status"), "accepted")
                                                ),
                                                // Case 2: currentUser is receiver and post author is requester
                                                criteriaBuilder.and(
                                                        criteriaBuilder.equal(friendRoot.get("receiver").get("userID"), currentUserId), criteriaBuilder.equal(friendRoot.get("sender").get("userID"), root.get("user").get("userID")),
                                                        criteriaBuilder.equal(friendRoot.get("status"), "accepted")
                                                )
                                        )
                                )
                        );

                // Add friends posts condition
                privacyPredicates.add(criteriaBuilder.greaterThan(friendshipSubquery, 0L));
            }

            // Apply privacy filter (public OR friends with friendship check)
            predicates.add(criteriaBuilder.or(privacyPredicates.toArray(new Predicate[0])));

            // Filter by subjects if provided
            if (subjects != null && !subjects.isEmpty()) {
                predicates.add(root.get("subjectOfThePost").in(subjects));
            }

            // LEFT JOIN with Reacts and Comments
            Join<Posts, Reacts> reactsJoin = root.join("reacts", JoinType.LEFT);
            Join<Posts, Comments> commentsJoin = root.join("comments", JoinType.LEFT);

            // GROUP BY postID
            query.groupBy(root.get("postID"));

            // Create expression for ORDER BY calculation
            Expression<Integer> subjectScore;
            if (subjects != null && !subjects.isEmpty()) {
                subjectScore = criteriaBuilder.<Integer>selectCase()
                        .when(root.get("subjectOfThePost").in(subjects), 100)
                        .otherwise(0);
            } else {
                subjectScore = criteriaBuilder.literal(0);
            }

            Expression<Long> reactCount = criteriaBuilder.countDistinct(reactsJoin.get("reactID"));
            Expression<Long> commentCount = criteriaBuilder.countDistinct(commentsJoin.get("commentID"));

            // Calculate score based on date (using DATEDIFF function)
            Expression<Double> daysDiff = criteriaBuilder.function(
                    "DATEDIFF",
                    Double.class,
                    criteriaBuilder.currentDate(),
                    root.get("postCreateAt")
            );
            Expression<Double> dateScore = criteriaBuilder.prod(daysDiff, -0.5);

            // Total score = subjectScore + (reactCount * 2) + commentCount + dateScore
            Expression<Double> totalScore = criteriaBuilder.sum(
                    criteriaBuilder.sum(
                            criteriaBuilder.sum(
                                    subjectScore.as(Double.class),
                                    criteriaBuilder.prod(reactCount.as(Double.class), 2.0)
                            ),
                            commentCount.as(Double.class)
                    ),
                    dateScore
            );

            // ORDER BY DESC
            query.orderBy(criteriaBuilder.desc(totalScore));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
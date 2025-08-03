package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Group;
import com.example.Web_Social.Entity.Posts;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface PostRepository extends JpaRepository<Posts, Long>, JpaSpecificationExecutor<Posts> {
    List<Posts> findByUserUserIDOrderByPostCreateAtDesc(Long userID);

    Page<Posts> findByUserUserID(Long userID, Pageable pageable);

    Page<Posts> findByUserUserIDAndPrivacyNot(Long userID, String privacy, Pageable pageable);

    Optional<Posts> findByPostIDAndPrivacyNot(Long postID, String privacy);

    Page<Posts> findByGroupOrderByPostCreateAtDesc(Group group, Pageable pageable);

    @Query("SELECT p FROM Posts p WHERE p.group IN (SELECT gm.group FROM GroupMember gm WHERE gm.user.userID = :userId) ORDER BY p.postCreateAt DESC")
    Page<Posts> findPostsFromJoinedGroups(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT p FROM Posts p WHERE p.group.privacy = 'PUBLIC' ORDER BY p.postCreateAt DESC")
    Page<Posts> findPostsFromPublicGroups(Pageable pageable);


    Page<Posts> findByUserUserIDAndSharedPostIsNotNull(Long userId, Pageable pageable);

    Page<Posts> findByUserUserIDInAndPrivacyIn(List<Long> userIds, List<String> privacy, Pageable pageable);


    //trả về danh sách các bài viết mà người dùng chưa tương tác (chưa like hoặc comment)
    @Query("SELECT p FROM Posts p WHERE p.user.userID = :userID AND p NOT IN " +
            "(SELECT r.post FROM Reacts r WHERE r.user.userID = :userID) " +
            "AND p NOT IN (SELECT c.post FROM Comments c WHERE c.user.userID = :userID)")
    Page<Posts> findPostsUserHasNotInteractedWith(@Param("userID") Long userID, Pageable pageable);

    // Truy vấn gợi ý
    @Query("SELECT p FROM Posts p " +
            "LEFT JOIN Reacts r ON p.postID = r.post.postID " +
            "LEFT JOIN Comments c ON p.postID = c.post.postID " +
            "WHERE (:subjects IS NULL OR p.subjectOfThePost IN :subjects) " + "AND p.privacy != 'deleted'" +
            "GROUP BY p.postID " +
            "ORDER BY " +
            "   (CASE WHEN (:subjects IS NOT NULL AND p.subjectOfThePost IN :subjects) THEN 100 ELSE 0 END) + " +
            "   (COUNT(DISTINCT r.reactID) * 2) + " +
            "   (COUNT(DISTINCT c.commentID)) + " +
            "   (CAST(FUNCTION('DATEDIFF', CURRENT_DATE, p.postCreateAt) AS double) * -0.5) " +
            "DESC")
    Page<Posts> findRecommendedPosts(
            @Param("subjects") Set<String> subjects,
            Pageable pageable
    );

    @Query("SELECT p FROM Posts p WHERE " +
            "p.user.userID = :targetUserId AND " +
            "p.sharedPost IS NOT NULL AND " +
            "p.privacy <> 'deleted' AND " +
            "(" +
            "  p.privacy = 'public' " +
            "  OR (p.privacy = 'friends' AND EXISTS (" +
            "    SELECT f FROM Friendship f WHERE " +
            "    ((f.sender.userID = :targetUserId AND f.receiver.userID = :currentUserId) OR " +
            "     (f.sender.userID = :currentUserId AND f.receiver.userID = :targetUserId)) AND " +
            "    f.status = 'ACCEPTED'" +
            "  )) " +
            "  OR (p.privacy = 'private' AND :currentUserId = :targetUserId)" +
            ")")
    Page<Posts> findSharedPostsByUserAndVisibility(
            @Param("targetUserId") Long targetUserId,
            @Param("currentUserId") Long currentUserId,
            Pageable pageable
    );

    // Truy vấn fallback
    @Query( value="SELECT p FROM Posts p " +
            "LEFT JOIN Reacts r ON p.postID = r.post.postID " +
            "LEFT JOIN Comments c ON p.postID = c.post.postID " +
            "GROUP BY p.postID " +
            "ORDER BY (COUNT(DISTINCT r.reactID) * 2 + COUNT(DISTINCT c.commentID) + (DATEDIFF(CURRENT_DATE, p.postCreateAt) * 0.1)) DESC",
            countQuery = "SELECT COUNT(DISTINCT p) FROM Posts p"
    )
    Page<Posts> findPopularPosts(Pageable pageable);

    // Tìm kiếm theo nội dung bài viết
    @Query("SELECT p FROM Posts p WHERE " +
            "LOWER(p.postContent) LIKE LOWER(CONCAT('%', :query, '%')) AND " +
            "p.privacy <> 'deleted'")
    Page<Posts> searchPosts(@Param("query") String query, Pageable pageable);

    @Query("SELECT p FROM Posts p " +
           "WHERE (:postId IS NULL OR p.postID = :postId) " +
           "AND (:userId IS NULL OR p.user.userID = :userId)")
    Page<Posts> findPostsForAdmin(
        @Param("postId") Long postId,
        @Param("userId") Long userId,
        Pageable pageable
    );

}

package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Posts;
import com.example.Web_Social.Entity.Reacts;
import com.example.Web_Social.Entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReactRepository extends JpaRepository<Reacts, Long> {
    int countByPost(Posts post);

    @Query("SELECT DISTINCT r.post FROM Reacts r WHERE r.user.userID = :userId")
    Page<Posts> findDistinctPostsByUserReacts(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT r.post FROM Reacts r " +
            "WHERE r.user.userID = :userId " +
            "GROUP BY r.post " +  // Group by post để loại bỏ trùng lặp
            "ORDER BY MAX(r.reactCreateAt) DESC")  // Sắp xếp theo thời gian react gần nhất
    Page<Posts> findLikedPostsByUser(@Param("userId") Long userId, Pageable pageable);

    boolean existsByUserAndPost_PostID(Users user, Long postId);
    boolean existsByUserAndComment_CommentID(Users user, Long commentId);

    @Query("SELECT r.comment.commentID, COUNT(r) FROM Reacts r WHERE r.comment.commentID IN :commentIds GROUP BY r.comment.commentID")
    List<Object[]> countReactsByCommentIds(@Param("commentIds") List<Long> commentIds);

    @Query("SELECT COUNT(r) FROM Reacts r WHERE r.comment.commentID = :commentId")
    long countByCommentCommentID(@Param("commentId") Long commentId);

    @Query("SELECT r.post.postID FROM Reacts r WHERE r.user.userID = :userId")
    List<Long> findPostIdsByUserUserID(@Param("userId") Long userId);

    // Lấy danh sách chủ đề từ các bài viết đã like
    @Query("SELECT DISTINCT p.subjectOfThePost FROM Reacts r " +
            "JOIN r.post p " + // JOIN với Posts thông qua trường 'post' trong React
            "WHERE r.user.userID = :userId")
    List<String> findSubjectsByUserId(@Param("userId") Long userId);

    // Tìm react theo user và post (cho trường hợp react post)
    @Query("SELECT r FROM Reacts r WHERE r.user.userID = :userId AND r.post.postID = :postId")
    Optional<Reacts> findByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);


    // Tìm react theo user và comment (cho trường hợp react comment)
    @Query("SELECT r FROM Reacts r WHERE r.user.userID = :userId AND r.comment.commentID = :commentId")
    Optional<Reacts> findByUserAndComment(@Param("userId") Long userId, @Param("commentId") Long commentId);


    @Query("SELECT r FROM Reacts r WHERE r.user = :user AND r.comment.commentID IN :commentIds")
    List<Reacts> findByUserAndComments(@Param("user") Users user, @Param("commentIds") List<Long> commentIds);
}


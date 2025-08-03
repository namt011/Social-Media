package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Comments;
import com.example.Web_Social.Entity.Posts;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comments, Long> {
    int countByPost(Posts post);


    @Query("SELECT DISTINCT p.subjectOfThePost FROM Comments c " +
            "JOIN c.post p " +
            "WHERE c.user.userID = :userId")
    List<String> findSubjectsByUserId(@Param("userId") Long userId);

    // Lấy comment gốc của post (không có parent)
    @Query("SELECT c FROM Comments c WHERE c.post.postID = :postId AND c.parentComment IS NULL")
    Page<Comments> findRootCommentsByPostId(@Param("postId") Long postId, Pageable pageable);

    // Lấy replies trực tiếp (1 cấp) của một comment
    @Query("SELECT c FROM Comments c WHERE c.parentComment.commentID = :parentCommentId")
    Page<Comments> findDirectRepliesByParentId(@Param("parentCommentId") Long parentCommentId, Pageable pageable);

    // Lấy tất cả comments thuộc root (bao gồm cả con cháu)
    @Query("SELECT c FROM Comments c WHERE c.rootCommentId = :rootCommentId")
    Page<Comments> findAllByRootCommentId(@Param("rootCommentId") Long rootCommentId, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Comments c WHERE c.rootCommentId = :rootCommentId")
    long countByRootCommentId(@Param("rootCommentId") Long rootCommentId);

}
package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Media;
import com.example.Web_Social.Entity.Posts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MediaRepository extends JpaRepository<Media, Long> {
    List<Media> findByPost_PostID(Long postId);
    List<Media> findByComment_commentID(Long commentId);
    Optional<Media> findByMediaID(Long mediaId);
    List<Media> findByPost(Posts post);
}

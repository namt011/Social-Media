package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Lấy thông báo theo user ID với phân trang và sắp xếp
    Page<Notification> findByUserUserIDOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // Đánh dấu tất cả thông báo là đã đọc
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user.userID = :userId AND n.isRead = false")
    void markAllAsRead(Long userId);

    // Đếm thông báo chưa đọc
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.userID = :userId AND n.isRead = false")
    Long countUnreadNotifications(Long userId);

    long countByUserUserIDAndIsReadFalse(Long userId);
}

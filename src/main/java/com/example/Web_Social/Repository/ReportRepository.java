package com.example.Web_Social.Repository;

import com.example.Web_Social.DTO.Report.ReportCountDTO;
import com.example.Web_Social.Entity.Posts;
import com.example.Web_Social.Entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface ReportRepository extends
        JpaRepository<Report, Long>,
        JpaSpecificationExecutor<Report> {

    @EntityGraph(attributePaths = {"reporter", "reportedUser", "reportedPost", "reportedComment", "reportedGroup"})
    Page<Report> findAll(Pageable pageable);

    long countByStatus(Report.ReportStatus status);

    Long countByReportedPost(Posts post);

    @Query("SELECT new com.example.Web_Social.DTO.Report.ReportCountDTO(u.userID, u.account.username, " +
            "CONCAT(u.userFirstName, ' ', u.userLastName), COUNT(r)) " +
            "FROM Users u JOIN Report r ON u.userID = r.reportedUser.userID " +
            "GROUP BY u.userID, u.account.username, u.userFirstName, u.userLastName " +
            "ORDER BY COUNT(r) DESC")
    List<ReportCountDTO> findMostReportedUsers(Pageable pageable);

    @Query("SELECT new com.example.Web_Social.DTO.Report.ReportCountDTO(u.userID, u.account.username, " +
            "CONCAT(u.userFirstName, ' ', u.userLastName), COUNT(r)) " +
            "FROM Users u JOIN Report r ON u.userID = r.reportedUser.userID " +
            "GROUP BY u.userID, u.account.username, u.userFirstName, u.userLastName " +
            "ORDER BY COUNT(r) DESC")
    List<ReportCountDTO> findUsersWithReportCounts(Pageable pageable);

    // Truy vấn mới để đếm tất cả report liên quan đến người dùng
    @Query("SELECT COUNT(r) FROM Report r " +
            "LEFT JOIN r.reportedUser ru " +
            "LEFT JOIN r.reportedPost rp " +
            "LEFT JOIN r.reportedComment rc " +
            "LEFT JOIN r.reportedGroup rg " +
            "WHERE (ru.userID = :userId) " +
            "OR (rp.user.userID = :userId) " +
            "OR (rc.user.userID = :userId) " +
            "OR (rg.owner.userID = :userId)")
    Long countAllReportsRelatedToUser(@Param("userId") Long userId);



    @Query("""
    SELECT r FROM Report r
    LEFT JOIN r.reportedPost p
    LEFT JOIN p.user pu
    LEFT JOIN r.reportedComment c
    LEFT JOIN c.user cu
    LEFT JOIN r.reportedGroup g
    LEFT JOIN g.owner go
    WHERE
        r.reportedUser.userID = :userId OR
        pu.userID = :userId OR
        cu.userID = :userId OR
        go.userID = :userId
    ORDER BY r.createdAt DESC
""")
    Page<Report> findAllReportsRelatedToUser(@Param("userId") Long userId, Pageable pageable);


    @Query("SELECT r.reportType as type, COUNT(r) as count FROM Report r GROUP BY r.reportType")
    Map<Report.ReportType, Long> countByReportType();


    long countByReportedGroupGroupID(Long groupId);
}

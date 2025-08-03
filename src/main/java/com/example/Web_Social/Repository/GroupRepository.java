package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Group;
import com.example.Web_Social.Entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GroupRepository extends JpaRepository<Group, Long> {
    @Query("SELECT g FROM Group g WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(g.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Group> searchGroups(@Param("query") String query, Pageable pageable);

    Page<Group> findByPrivacy(Group.GroupPrivacy privacy, Pageable pageable);

    // Tìm kiếm nhóm theo tên
    @Query("SELECT g FROM Group g WHERE g.privacy = 'PUBLIC' AND g.name LIKE %:keyword%")
    Page<Group> searchPublicGroups(@Param("keyword") String keyword, Pageable pageable);

    // Tìm tất cả nhóm mà user là thành viên
    @Query("SELECT g FROM Group g JOIN g.members m WHERE m.user.userID = :userId")
    Page<Group> findGroupsByMemberId(@Param("userId") Long userId, Pageable pageable);

    // Tìm tất cả nhóm do user tạo
    Page<Group> findByOwner(Users owner, Pageable pageable);

    Optional<Group> findByName(String name);

    @Query("SELECT COUNT(gm) FROM GroupMember gm WHERE gm.group.groupID = :groupId")
    int countMembers(@Param("groupId") Long groupId);

    @Query("SELECT g FROM Group g " +
            "WHERE (:groupId IS NULL OR g.groupID = :groupId)")
    Page<Group> findGroupsWithFilters(
            @Param("groupId") Long groupId,
            Pageable pageable
    );

    @Query("SELECT COUNT(gm) FROM GroupMember gm WHERE gm.group.groupID = :groupId")
    Long countMembersByGroupId(@Param("groupId") Long groupId);

    @Query("SELECT COUNT(r) FROM Report r WHERE r.reportedGroup.groupID = :groupId")
    Long countReportsByGroupId(@Param("groupId") Long groupId);

    @Query("SELECT g FROM Group g WHERE g.privacy = 'PUBLIC' " +
            "AND g.id NOT IN (SELECT gm.group.id FROM GroupMember gm WHERE gm.user.userID = :userId)")
    Page<Group> findPublicGroupsNotJoinedByUser(@Param("userId") Long userId, Pageable pageable);
}

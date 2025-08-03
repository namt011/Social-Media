package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Group;
import com.example.Web_Social.Entity.GroupMember;
import com.example.Web_Social.Entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    Optional<GroupMember> findByGroupAndUser(Group group, Users user);

    List<GroupMember> findByGroup(Group group);

    @Query("SELECT gm FROM GroupMember gm WHERE gm.group.groupID = :groupId AND gm.role IN ('ADMIN', 'MODERATOR')")
    List<GroupMember> findAdminsAndModerators(@Param("groupId") Long groupId);

    // Đếm số thành viên trong nhóm
    long countByGroup(Group group);

    // Kiểm tra user có phải là admin/mod của nhóm không
    @Query("SELECT COUNT(gm) > 0 FROM GroupMember gm WHERE gm.group.groupID = :groupId AND gm.user.userID = :userId AND gm.role IN ('ADMIN', 'MODERATOR')")
    boolean isUserAdminOrModerator(@Param("groupId") Long groupId, @Param("userId") Long userId);

    // Kiểm tra user có phải là admin của nhóm không
    @Query("SELECT COUNT(gm) > 0 FROM GroupMember gm WHERE gm.group.groupID = :groupId AND gm.user.userID = :userId AND gm.role = 'ADMIN'")
    boolean isUserAdmin(@Param("groupId") Long groupId, @Param("userId") Long userId);


    Long countByGroupGroupID(Long groupId);

    Page<GroupMember> findByGroupGroupID(Long groupId, Pageable pageable);

}
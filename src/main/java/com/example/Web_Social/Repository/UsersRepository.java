package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users,Long> {
    Optional<Users> findById(Long userID);

    @Query("SELECT u FROM Users u LEFT JOIN FETCH u.interests WHERE u.userID = :userId")
    Optional<Users> findByIdWithInterests(@Param("userId") Long userId);

    @Query("SELECT u FROM Users u JOIN Accounts a ON u.userID = a.user.userID WHERE a.username = :username")
    Optional<Users> findByUsername(@Param("username") String username);


    // Thêm phương thức tìm kiếm theo tên
    @Query("SELECT u FROM Users u WHERE " +
            "LOWER(CONCAT(u.userFirstName, ' ', u.userLastName)) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.userFirstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.userLastName) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Users> searchUsersByName(@Param("query") String query, Pageable pageable);

    Optional<Users> findByAccount_Username(String username);

    Page<Users> findByUserFirstNameContainingOrUserLastNameContainingOrAccount_EmailContainingOrAccount_UsernameContaining(
            String firstName, String lastName, String email, String username, Pageable pageable);
}

package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Friendship;
import com.example.Web_Social.Entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @Query("SELECT f FROM Friendship f WHERE " +
            "(f.sender = :user1 AND f.receiver = :user2) OR " +
            "(f.sender = :user2 AND f.receiver = :user1)")
    Optional<Friendship> findFriendshipBetweenUsers(
            @Param("user1") Users user1,
            @Param("user2") Users user2
    );

    @Query("SELECT f.sender.userID FROM Friendship f WHERE f.receiver.userID = :userId AND f.status = 'ACCEPTED' " +
            "UNION " +
            "SELECT f.receiver.userID FROM Friendship f WHERE f.sender.userID = :userId AND f.status = 'ACCEPTED'")
    List<Long> findFriendUserIds(@Param("userId") Long userId);

    List<Friendship> findBySenderAndStatus(Users sender, Friendship.FriendshipStatus status);

    List<Friendship> findByReceiverAndStatus(Users receiver, Friendship.FriendshipStatus status);

    List<Friendship> findBySenderOrReceiverAndStatus(
            Users user1,
            Users user2,
            Friendship.FriendshipStatus status
    );
    
}
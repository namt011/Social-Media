package com.example.Web_Social.Repository;

import com.example.Web_Social.Entity.Accounts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountsRepository extends JpaRepository<Accounts, Long> {
    Optional<Accounts> findByUsername(String username);

    Optional<Accounts> findByEmail(String email);
}

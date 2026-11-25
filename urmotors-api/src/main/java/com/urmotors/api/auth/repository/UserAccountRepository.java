package com.urmotors.api.auth.repository;

import com.urmotors.api.auth.entity.UserAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByEmail(String email);

    Page<UserAccount> findByEmailContainingIgnoreCase(
            String email,
            Pageable pageable
    );

    boolean existsByEmail(String email);
}

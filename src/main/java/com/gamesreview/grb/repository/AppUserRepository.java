package com.gamesreview.grb.repository;

import com.gamesreview.grb.entity.AccountStatus;
import com.gamesreview.grb.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    Optional<AppUser> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    List<AppUser> findByStatus(AccountStatus status);

    List<AppUser> findByStatusAndExpiresAtBefore(AccountStatus status, Instant instant);
}

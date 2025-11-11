package com.uber.admin.repository;

import com.uber.admin.entity.AdminUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    Optional<AdminUser> findByUsername(String username);

    Optional<AdminUser> findByEmail(String email);

    List<AdminUser> findByRole(AdminUser.AdminRole role);

    List<AdminUser> findByActive(Boolean active);

    List<AdminUser> findByDepartment(String department);

    @Query("SELECT a FROM AdminUser a WHERE a.lastLoginAt >= :startDate")
    List<AdminUser> findActiveAdmins(LocalDateTime startDate);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}

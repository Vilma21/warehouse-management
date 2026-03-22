package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    @Query("""
        select distinct u from User u
        left join fetch u.userRoles ur
        left join fetch ur.role
        where u.username = :username
    """)
    Optional<User> findByUsernameWithRoles(@Param("username") String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<User> findByEmailAndEnabledTrue(String email);}

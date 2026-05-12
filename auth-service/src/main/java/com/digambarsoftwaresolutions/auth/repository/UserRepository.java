package com.digambarsoftwaresolutions.auth.repository;



import com.digambarsoftwaresolutions.auth.entity.Role;
import com.digambarsoftwaresolutions.auth.entity.SubscriptionPlan;
import com.digambarsoftwaresolutions.auth.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByUserId(Long userId);
    boolean existsByEmail(String email);
    List<UserEntity> findAllByRole(Role role);
    List<UserEntity> findBySubscription(SubscriptionPlan plan);
    List<UserEntity> findByIsActive(Boolean isActive);
    void deleteByUserId(Long userId);
}

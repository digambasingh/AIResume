package com.digambarsoftwaresolutions.resume.repository;

import com.digambarsoftwaresolutions.resume.entity.ResumeEntity;
import com.digambarsoftwaresolutions.resume.entity.ResumeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<ResumeEntity, Long> {
    List<ResumeEntity> findByUserIdAndIsDeletedFalse(Long userId);
    Optional<ResumeEntity> findByIdAndUserIdAndIsDeletedFalse(Long id, Long userId);
    List<ResumeEntity> findByIsPublicTrueAndIsDeletedFalse();
    long countByIsPublicTrueAndIsDeletedFalse();
    long countByIsDeletedFalse();
}

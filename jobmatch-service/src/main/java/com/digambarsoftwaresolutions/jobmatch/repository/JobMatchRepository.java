package com.digambarsoftwaresolutions.jobmatch.repository;

import com.digambarsoftwaresolutions.jobmatch.entity.JobMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobMatchRepository extends JpaRepository<JobMatch, Long> {
    List<JobMatch> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    @Query("SELECT j FROM JobMatch j WHERE j.userId = :userId AND j.isBookmarked = true ORDER BY j.createdAt DESC")
    List<JobMatch> findBookmarksByUserId(@Param("userId") Long userId);
}

package com.digambarsoftwaresolutions.feedback.repository;


import com.digambarsoftwaresolutions.feedback.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByUserEmail(String userEmail);
}

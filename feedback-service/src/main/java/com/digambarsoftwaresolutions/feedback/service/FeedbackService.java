package com.digambarsoftwaresolutions.feedback.service;


import com.digambarsoftwaresolutions.feedback.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    public final FeedbackRepository feedbackRepository;

    public void save() {}
}

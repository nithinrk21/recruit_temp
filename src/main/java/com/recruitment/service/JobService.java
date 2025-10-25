package com.recruitment.service;

import com.recruitment.entity.Job;
import com.recruitment.entity.User;
import com.recruitment.repository.JobRepository;
import com.recruitment.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobService(JobRepository jobRepository, UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    // For Admins
    public Job save(Job job) {
        return jobRepository.save(job);
    }

    // For Both Roles
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
    }

    // For Admin (List of all users)
    public List<User> getAllApplicants() {
        return userRepository.findAll();
    }

    // For Everyone
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    // For Applicants
    public void applyForJob(String email, Long jobId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!user.getAppliedJobs().contains(job)) {
            user.getAppliedJobs().add(job);
            userRepository.save(user);
        } else {
            throw new RuntimeException("You have already applied for this job!");
        }
    }
}

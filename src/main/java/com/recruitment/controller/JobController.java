package com.recruitment.controller;

import com.recruitment.entity.Job;
import com.recruitment.entity.User;
import com.recruitment.repository.UserRepository;
import com.recruitment.service.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
public class JobController {

    private final JobService jobService;
    private final UserRepository userRepository;

    public JobController(JobService jobService, UserRepository userRepository) {
        this.jobService = jobService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Job>> getAll() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @PostMapping("/apply")
    public ResponseEntity<String> apply(@RequestParam("jobId") Long jobId,
                                        Authentication auth) {
        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Job job = jobService.getJobById(jobId);

        user.getAppliedJobs().add(job);
        userRepository.save(user);
        return ResponseEntity.ok("✅ Applied to job: " + job.getTitle());
    }
}

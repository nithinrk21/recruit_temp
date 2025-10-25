package com.recruitment.controller;

import com.recruitment.entity.Job;
import com.recruitment.entity.Profile;
import com.recruitment.entity.User;
import com.recruitment.repository.ProfileRepository;
import com.recruitment.repository.UserRepository;
import com.recruitment.service.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.context.SecurityContextHolder;



import java.util.List;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*") // optional but recommended
public class AdminController {

    private final JobService jobService;
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;

    public AdminController(JobService jobService,
                           UserRepository userRepository,
                           ProfileRepository profileRepository) {
        this.jobService = jobService;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/job")
    public ResponseEntity<Job> createJob(@RequestBody Job job) {
        return ResponseEntity.ok(jobService.save(job));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/job/{id}")
    public ResponseEntity<Job> getJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/applicants")
    public ResponseEntity<List<User>> getAllApplicants() {
        System.out.println("Authorities: " + SecurityContextHolder.getContext().getAuthentication().getAuthorities());
        List<User> applicants = userRepository.findAll().stream()
                .filter(user -> "ROLE_APPLICANT".equals(user.getRole()))
                .toList();
        return ResponseEntity.ok(applicants);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/applicant/{applicantId}")
    public ResponseEntity<Profile> getApplicantProfile(@PathVariable Long applicantId) {
        // First find the user to ensure they exist and are an applicant
        User user = userRepository.findById(applicantId).orElse(null);
        if (user == null || !"ROLE_APPLICANT".equals(user.getRole())) {
            return ResponseEntity.notFound().build();
        }
        
        // Get the user's profile
        Profile profile = user.getProfile();
        if (profile == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(profile);
    }
}

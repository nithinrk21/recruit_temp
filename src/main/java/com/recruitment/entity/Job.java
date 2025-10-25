package com.recruitment.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private LocalDateTime postedOn = LocalDateTime.now();
    private int totalApplications;
    private String companyName;

    @ManyToOne
    @JoinColumn(name = "posted_by_id")
    private User postedBy;
}

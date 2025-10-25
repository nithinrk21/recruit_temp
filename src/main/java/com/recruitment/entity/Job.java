package com.recruitment.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private String location;
    private String department;
    private Double salary;
    private Date createdAt = new Date();

    @ManyToMany(mappedBy = "appliedJobs")
    @JsonIgnoreProperties("appliedJobs")   // <– prevent looping back
    private List<User> applicants = new ArrayList<>();
}

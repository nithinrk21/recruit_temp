package com.recruitment.entity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.util.*;



@Entity
@Data
@Table(name = "user")
public class User {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String address;

    /**
     * Store role in Spring format:
     *   - ROLE_ADMIN
     *   - ROLE_APPLICANT
     */
    @Column(name = "role", nullable = false)
    private String role;

    private String passwordHash;

    private String profileHeadline;

    @OneToOne(mappedBy = "applicant", cascade = CascadeType.ALL)
    private Profile profile;

    @ManyToMany
    @JoinTable(
            name = "job_applications",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "job_id")
    )
    @JsonIgnoreProperties("applicants")     // <– stop looping into Job again
    private List<Job> appliedJobs = new ArrayList<>();
}

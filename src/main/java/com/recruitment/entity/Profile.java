package com.recruitment.entity;

import jakarta.persistence.*;
import lombok.Data;
@Entity
@Data
public class Profile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "applicant_id")
    private User applicant;

    private String resumeFileAddress;
    private String skills;
    private String education;
    private String experience;
    private String name;
    private String email;
    private String phone;
}

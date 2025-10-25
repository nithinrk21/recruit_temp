package com.recruitment.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Data
public class Profile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "applicant_id")
    @JsonIgnore
    private User applicant;

    private String resumeFileAddress;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String skills;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String education;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String experience;
    private String name;
    private String email;
    private String phone;
}

package com.recruitment.dto;

import lombok.Data;

@Data
public class SignupRequest {
    private String name;
    private String email;
    private String password;
    private String userType; // "Admin" or "Applicant"
    private String address;
    private String profileHeadline;
}

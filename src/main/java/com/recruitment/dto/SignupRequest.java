package com.recruitment.dto;

import lombok.Data;

@Data
public class SignupRequest {
    private String name;
    private String email;
    private String password;
    private String userType;
    private String address;
    private String profileHeadline;
    private String role;
}

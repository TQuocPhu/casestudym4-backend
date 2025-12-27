package com.casestudy.request;

import lombok.Data;

@Data
public class SignupRequest {
    private String email;
    private String username;
    private String fullName;
    private String otp;
    private String password;
}

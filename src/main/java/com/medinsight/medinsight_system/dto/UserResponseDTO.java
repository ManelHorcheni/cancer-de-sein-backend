package com.medinsight.medinsight_system.dto;

import lombok.Data;

import java.util.Date;

@Data
public class UserResponseDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String role;
    private String phone;
    private String address;
    private boolean enabled;
    private Date createdAt;
}
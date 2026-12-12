package com.baseltrack.dto.response;
import java.time.Instant;
public record UserResponse(Long userId,String username,String firstName,String lastName,String email,
 String mobileNumber,String status,Instant createdAt) {}

package com.baseltrack.dto.response;
import java.time.Instant; import java.util.List;
public record LoginResponse(String accessToken,String refreshToken,Long userId,String username,
 String role,List<String> bankAccess,Instant loginTime) {}

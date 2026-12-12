package com.baseltrack.service;
import com.baseltrack.dto.response.SessionValidationResponse;
import java.util.UUID;
public interface InternalIdentityService {SessionValidationResponse sessionValid(UUID sessionId,String userId);}

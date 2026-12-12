package com.baseltrack.service;
import com.baseltrack.dto.response.*;
import java.util.UUID;
public interface SessionService {PageResponse<SessionResponse> list(Long userId,String status,int page,int size);SessionResponse get(UUID sessionId);void terminate(UUID sessionId,String traceId);}

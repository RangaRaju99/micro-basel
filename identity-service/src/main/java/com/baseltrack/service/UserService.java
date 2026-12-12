package com.baseltrack.service;
import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
public interface UserService {
 UserResponse create(CreateUserRequest request,String traceId);
 UserResponse update(Long userId,UpdateUserRequest request,String traceId);
 UserResponse get(Long userId,String traceId);
 PageResponse<UserResponse> list(Long roleId,Long bankId,String status,int page,int size,String sortBy,String direction,String traceId);
 UserResponse activate(Long userId,String traceId);
 UserResponse deactivate(Long userId,String traceId);
 UserResponse unlock(Long userId,String traceId);
}

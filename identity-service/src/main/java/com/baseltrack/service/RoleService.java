package com.baseltrack.service;
import com.baseltrack.dto.request.RoleRequest; import com.baseltrack.dto.response.*;
public interface RoleService {RoleResponse create(RoleRequest request,String traceId);RoleResponse update(Long roleId,RoleRequest request,String traceId);RoleResponse get(Long roleId);PageResponse<RoleResponse> list(int page,int size,String sortBy,String direction);void delete(Long roleId,String traceId);}

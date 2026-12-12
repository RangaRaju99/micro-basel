package com.baseltrack.dto.response;
import java.util.List;
public record RoleResponse(Long roleId,String roleName,String roleDescription,List<String> permissions,String status) {}

package com.baseltrack.security;
import java.util.List;
public record AuthorizationContext(String role,List<String> permissions,List<String> bankIds) {}

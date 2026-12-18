package com.baseltrack.service.impl;import com.baseltrack.dto.request.CreateIdentityRequest;import com.baseltrack.dto.response.IdentityResponse;import com.baseltrack.entity.IdentityRecord;import com.baseltrack.exception.ResourceNotFoundException;import com.baseltrack.repository.IdentityRepository;import com.baseltrack.service.IdentityService;import org.springframework.security.access.prepost.*;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.util.List;/**
 * Implements identity record operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies identity access rules and coordinates identity record persistence.
 */
@Service @Transactional public class IdentityServiceImpl implements IdentityService{private final IdentityRepository repo;public IdentityServiceImpl(IdentityRepository r){repo=r;}@PreAuthorize("hasRole('ADMIN')")public IdentityResponse create(CreateIdentityRequest x){return map(repo.save(new IdentityRecord(x.name())));}@Transactional(readOnly=true)@PostAuthorize("returnObject != null")public IdentityResponse get(Long id){return map(repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Identity not found")));}@Transactional(readOnly=true)@PreAuthorize("isAuthenticated()")public List<IdentityResponse>list(){return repo.findAll().stream().map(this::map).toList();}private IdentityResponse map(IdentityRecord x){return new IdentityResponse(x.getId(),x.getName(),x.getStatus(),x.getCreatedAt());}}

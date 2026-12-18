package com.baseltrack.service.impl;
import com.baseltrack.dto.request.*;import com.baseltrack.dto.response.*;import com.baseltrack.entity.CodeMaster;import com.baseltrack.enums.CodeMasterStatus;import com.baseltrack.exception.*;import com.baseltrack.mapper.CodeMasterMapper;import com.baseltrack.repository.*;import com.baseltrack.service.CodeMasterService;
import org.springframework.data.domain.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;import java.util.Set;
/**
 * Implements code master business operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional public class CodeMasterServiceImpl implements CodeMasterService{
 private final CodeMasterRepository codes;private final CodeMasterMapper mapper;
 public CodeMasterServiceImpl(CodeMasterRepository codes,CodeMasterMapper mapper){this.codes=codes;this.mapper=mapper;}
 @Override @PreAuthorize("hasAuthority('CODE_MASTER_CREATE')") public CodeMasterResponse create(CodeMasterRequest r,String trace){if(codes.findByCodeTypeAndCodeValue(r.codeType(),r.codeValue()).isPresent())throw new DuplicateResourceException("Code master already exists");CodeMaster c=mapper.toEntity(r);c.setStatus(parseStatus(r.status()).name());return mapper.toResponse(codes.save(c));}
 @Override @PreAuthorize("hasAuthority('CODE_MASTER_UPDATE')") public CodeMasterResponse update(Long id,CodeMasterUpdateRequest r,String trace){CodeMaster c=codes.findById(id).orElseThrow(()->new ResourceNotFoundException("Code master not found"));if(!r.codeValue().equals(c.getCodeValue())&&codes.findByCodeTypeAndCodeValue(c.getCodeType(),r.codeValue()).isPresent())throw new DuplicateResourceException("Code master already exists");mapper.update(r,c);c.setStatus(parseStatus(r.status()).name());return mapper.toResponse(codes.save(c));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('CODE_MASTER_READ')") public CodeMasterResponse get(Long id){return mapper.toResponse(codes.findById(id).orElseThrow(()->new ResourceNotFoundException("Code master not found")));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('CODE_MASTER_READ')") public PageResponse<CodeMasterResponse> list(String codeType,String status,int page,int size,String sortBy,String sortDirection){if(!Set.of("codeType","codeValue","status","createdAt").contains(sortBy))throw new InvalidRequestException("Unsupported sort field");String field="createdAt".equals(sortBy)?"created_at":sortBy;Sort sort="DESC".equalsIgnoreCase(sortDirection)?Sort.by(field).descending():Sort.by(field).ascending();Page<CodeMaster> result=codes.findAll(PageRequest.of(page,size,sort));if(codeType!=null||status!=null){java.util.List<CodeMaster> filtered=result.getContent().stream().filter(c->codeType==null||codeType.equals(c.getCodeType())).filter(c->status==null||status.equals(c.getStatus())).toList();result=new org.springframework.data.domain.PageImpl<>(filtered,PageRequest.of(page,size,sort),filtered.size());}return new PageResponse<>(mapper.toResponses(result.getContent()),page,size,result.getTotalElements(),result.getTotalPages(),result.isFirst(),result.isLast());}
 @Override @PreAuthorize("hasAuthority('CODE_MASTER_DELETE')") public void delete(Long id,String trace){if(!codes.existsById(id))throw new ResourceNotFoundException("Code master not found");throw new InvalidStateException("Code master deletion requires reference-usage verification");}
 private static CodeMasterStatus parseStatus(String status){try{return CodeMasterStatus.valueOf(status);}catch(IllegalArgumentException failure){throw new InvalidRequestException("Invalid code status");}}
}

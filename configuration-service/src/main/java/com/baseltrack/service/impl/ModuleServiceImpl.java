package com.baseltrack.service.impl;
import com.baseltrack.dto.request.*;import com.baseltrack.dto.response.*;import com.baseltrack.entity.ModuleMaster;import com.baseltrack.enums.ModuleStatus;import com.baseltrack.exception.*;import com.baseltrack.mapper.ModuleMapper;import com.baseltrack.repository.*;import com.baseltrack.service.ModuleService;
import org.springframework.data.domain.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
/**
 * Implements module business operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional public class ModuleServiceImpl implements ModuleService{
 private final ModuleMasterRepository modules;private final SystemConfigurationRepository configurations;private final ModuleMapper mapper;
 public ModuleServiceImpl(ModuleMasterRepository m,SystemConfigurationRepository c,ModuleMapper mapper){modules=m;configurations=c;this.mapper=mapper;}
 @Override @PreAuthorize("hasAuthority('MODULE_CREATE')") public ModuleResponse create(ModuleRequest r,String trace){if(modules.findByCode(r.moduleCode()).isPresent())throw new DuplicateResourceException("Module code already exists");ModuleMaster m=mapper.toEntity(r);m.setStatus(parseStatus(r.status()).name());return mapper.toResponse(modules.save(m));}
 @Override @PreAuthorize("hasAuthority('MODULE_UPDATE')") public ModuleResponse update(Long id,ModuleUpdateRequest r,String trace){ModuleMaster m=modules.findById(id).orElseThrow(()->new ResourceNotFoundException("Module not found"));mapper.update(r,m);m.setStatus(parseStatus(r.status()).name());return mapper.toResponse(modules.save(m));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('MODULE_READ')") public ModuleResponse get(Long id){return mapper.toResponse(modules.findById(id).orElseThrow(()->new ResourceNotFoundException("Module not found")));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('MODULE_READ')") public PageResponse<ModuleResponse> list(String status,int page,int size,String sortBy,String sortDirection){if(!Set.of("code","name","status","createdAt").contains(sortBy))throw new InvalidRequestException("Unsupported sort field");String field="createdAt".equals(sortBy)?"created_at":sortBy;Sort sort="DESC".equalsIgnoreCase(sortDirection)?Sort.by(field).descending():Sort.by(field).ascending();Page<ModuleMaster> result=modules.findAll(PageRequest.of(page,size,sort));if(status!=null)result=new org.springframework.data.domain.PageImpl<>(result.getContent().stream().filter(m->status.equals(m.getStatus())).toList(),PageRequest.of(page,size,sort),result.getTotalElements());return new PageResponse<>(mapper.toResponses(result.getContent()),page,size,result.getTotalElements(),result.getTotalPages(),result.isFirst(),result.isLast());}
 @Override @PreAuthorize("hasAuthority('MODULE_DELETE')") public void delete(Long id,String trace){ModuleMaster m=modules.findById(id).orElseThrow(()->new ResourceNotFoundException("Module not found"));if(configurations.findAll().stream().anyMatch(c->id.equals(c.getModuleId())))throw new InvalidStateException("Module is in use");modules.delete(m);}
 private static ModuleStatus parseStatus(String status){try{return ModuleStatus.valueOf(status);}catch(IllegalArgumentException failure){throw new InvalidRequestException("Invalid module status");}}
}

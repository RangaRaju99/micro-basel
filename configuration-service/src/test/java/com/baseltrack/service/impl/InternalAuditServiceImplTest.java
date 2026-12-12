package com.baseltrack.service.impl;
import com.baseltrack.dto.request.AuditTrailRequest;
import com.baseltrack.entity.AuditTrail;
import com.baseltrack.mapper.AuditTrailMapper;
import com.baseltrack.repository.AuditTrailRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.baseltrack.mapper.AuditTrailMapperImpl;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class InternalAuditServiceImplTest {
 @Mock AuditTrailRepository repository;
 @Test void duplicateEventReturnsExistingAuditRecord(){UUID id=UUID.randomUUID();AuditTrail existing=new AuditTrail();existing.setEventId(id);when(repository.findByEventId(id)).thenReturn(Optional.of(existing));InternalAuditServiceImpl service=new InternalAuditServiceImpl(repository,new AuditTrailMapperImpl());var request=new AuditTrailRequest("CONFIGURATION","UPDATE","SystemConfiguration","1",Map.of(),Map.of());var result=service.accept(id.toString(),request,"calculation-service",42L,"trace");assertEquals(id,result.eventId());verify(repository,never()).save(any());}
}

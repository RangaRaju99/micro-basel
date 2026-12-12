package com.baseltrack.repository; import com.baseltrack.entity.QueryAttachment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface QueryAttachmentRepository extends JpaRepository<QueryAttachment,Long>{List<QueryAttachment> findByQueryId(Long id);}

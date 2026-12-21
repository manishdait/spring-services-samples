package com.example.springsamples.tenant;

import com.openelements.spring.base.tenant.RepositoryWithTenantSupport;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NoteRepository extends RepositoryWithTenantSupport<NoteEntity, UUID> {
  Page<NoteEntity> findAllByTenantId(String tenantId, Pageable pageable);
}

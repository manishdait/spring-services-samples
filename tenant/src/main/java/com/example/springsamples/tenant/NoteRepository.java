package com.example.springsamples.tenant;

import com.openelements.spring.base.tenant.RepositoryWithTenantSupport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface NoteRepository extends RepositoryWithTenantSupport<NoteEntity, UUID> {
  Page<NoteEntity> findAllByTenantId(String tenantId, Pageable pageable);
}

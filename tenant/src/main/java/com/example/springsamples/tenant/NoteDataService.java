package com.example.springsamples.tenant;

import com.openelements.spring.base.tenant.AbstractMultitenantDbBackedDataService;
import com.openelements.spring.base.tenant.RepositoryWithTenantSupport;
import com.openelements.spring.base.tenant.TenantService;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class NoteDataService extends AbstractMultitenantDbBackedDataService<NoteEntity, NoteDto> {
  private final NoteRepository repository;
  private final TenantService tenantService;

  public NoteDataService(
      NoteRepository repository,
      ApplicationEventPublisher eventPublisher,
      TenantService tenantService) {
    super(eventPublisher);
    this.repository = repository;
    this.tenantService = tenantService;
  }

  @Override
  protected RepositoryWithTenantSupport<NoteEntity, UUID> getRepository() {
    return repository;
  }

  @Override
  protected TenantService getTenantService() {
    return tenantService;
  }

  @Override
  protected NoteDto mapToData(NoteEntity entity) {
    return new NoteDto(
        entity.getId(), entity.getTitle(), entity.getCreatedAt(), entity.getUpdatedAt());
  }

  @Override
  protected NoteEntity updateEntity(NoteEntity entity, NoteDto data) {
    entity.setTitle(data.title());
    return entity;
  }

  @Override
  protected NoteEntity createNewEntity() {
    return new NoteEntity();
  }

  @Override
  public @NonNull Page<NoteDto> findAll(@NonNull Pageable pageable) {
    return repository
        .findAllByTenantId(getCurrentTenant(), pageable)
        .map(t -> new NoteDto(t.id(), t.getTitle(), t.getCreatedAt(), t.getUpdatedAt()));
  }
}

package com.example.springsamples.core.tags;

import com.openelements.spring.base.problem.ProblemException;
import com.openelements.spring.base.problem.StandardProblemType;
import com.openelements.spring.base.services.tag.TagDataService;
import com.openelements.spring.base.services.tag.TagDto;
import com.openelements.spring.base.services.tag.TagEntity;
import com.openelements.spring.base.services.tag.TagRepository;
import java.util.Objects;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class TagService {
  private final TagDataService tags;
  private final TagRepository tagRepository;

  public TagService(@NonNull TagDataService tags, @NonNull TagRepository tagRepository) {
    this.tags = tags;
    this.tagRepository = tagRepository;
  }

  public TagDto createTag(final @NonNull TagDto request) {
    Objects.requireNonNull(request, "request must not be null");
    return tags.save(request);
  }

  public Page<TagDto> findAllTags(Pageable pageable) {
    Objects.requireNonNull(pageable, "pageable must not be null");
    return tagRepository.findAll(pageable).map(TagDto::fromEntity);
  }

  public TagDto findByName(final @NonNull String name) {
    Objects.requireNonNull(name, "name must not be null");
    return TagDto.fromEntity(findByNameOrThrow(name));
  }

  public void deleteById(final @NonNull UUID id) {
    Objects.requireNonNull(id, "id must not be null");

    if (!tags.existsById(id)) {
      throw new ProblemException(StandardProblemType.NOT_FOUND, "No tag " + id);
    }
    tags.delete(id);
  }

  public TagEntity findByNameOrThrow(final @NonNull String name) {
    Objects.requireNonNull(name, "name must not be null");

    return tagRepository
        .findByNameIgnoreCase(name)
        .orElseThrow(() ->
            new ProblemException(
                StandardProblemType.NOT_FOUND, "Tag not found with name: " + name));
  }
}

package com.example.springsamples.core.comment;

import com.openelements.spring.base.problem.ProblemException;
import com.openelements.spring.base.problem.StandardProblemType;
import com.openelements.spring.base.services.comment.CommentCreateDto;
import com.openelements.spring.base.services.comment.CommentDto;
import com.openelements.spring.base.services.comment.CommentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comments")
@Tag(
    name = "Comments REST API (JWT Authentication)",
    description =
        "Provides endpoints for creating and managing comments. All endpoints require JWT-based authentication.")
@SecurityRequirement(name = "JWT Authentication")
public class CommentApiController {
  private final CommentService commentService;

  public CommentApiController(@NonNull CommentService commentService) {
    this.commentService = commentService;
  }

  @GetMapping
  public ResponseEntity<Page<CommentDto>> getComments(@PageableDefault Pageable pageable) {
    return ResponseEntity.ok().body(commentService.findAll(pageable));
  }

  @GetMapping("/{id}")
  public ResponseEntity<CommentDto> getCommentById(@PathVariable UUID id) {
    var comment =
        commentService
            .findById(id)
            .orElseThrow(() ->
                new ProblemException(
                    StandardProblemType.NOT_FOUND, "No comment found with id: " + id));
    return ResponseEntity.ok().body(comment);
  }

  @PostMapping
  public ResponseEntity<CommentDto> createComment(@RequestBody CommentCreateDto request) {
    var dto = new CommentDto(null, request.text(), null, null, null);
    return ResponseEntity.status(HttpStatus.CREATED).body(commentService.save(dto));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<CommentDto> deleteComment(@PathVariable UUID id) {
    if (!commentService.existsById(id)) {
      throw new ProblemException(StandardProblemType.NOT_FOUND, "No comment found with id: " + id);
    }
    commentService.delete(id);
    return ResponseEntity.ok().build();
  }
}

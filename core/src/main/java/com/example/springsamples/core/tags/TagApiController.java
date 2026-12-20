package com.example.springsamples.core.tags;

import com.openelements.spring.base.services.tag.TagDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tags")
@Tag(
    name = "Tags REST API (JWT Authentication)",
    description =
        "Provides endpoints for creating and managing tags. All endpoints require JWT-based authentication.")
@SecurityRequirement(name = "JWT Authentication")
public class TagApiController {
  private final TagService tagService;

  public TagApiController(@NonNull TagService tagService) {
    this.tagService = tagService;
  }

  @PostMapping
  @Operation(
      summary = "Create a tag",
      description =
          "Creates a new tag using the provided details. Requires JWT-based authentication.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Tag created successfully.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Page.class),
                examples =
                    @ExampleObject(
                        name = "TagCreated",
                        summary = "Successfully created tag",
                        value =
                            """
                            {
                              "id": "204361af-efe6-4242-b1ce-b423c3875721",
                              "name": "sold",
                              "description": "The book is solds",
                              "color": "#4287f5"
                            }
                            """))),
    @ApiResponse(
        responseCode = "401",
        description = "Authentication is required or the provided JWT is invalid or expired.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
  })
  public ResponseEntity<TagDto> createTag(@RequestBody TagDto request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(tagService.createTag(request));
  }

  @GetMapping
  @Operation(
      summary = "Get tag by name",
      description = "Retrieves a tag by its unique name. Requires JWT-based authentication.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Tags retrieved successfully.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Page.class),
                examples =
                    @ExampleObject(
                        name = "Tags",
                        summary = "Paginated list of tags",
                        value =
                            """
                                 {
                                    "content": [
                                       {
                                         "id": "204361af-efe6-4242-b1ce-b423c3875721",
                                         "name": "sold",
                                         "description": "The book is solds",
                                         "color": "#4287f5"
                                       }
                                    ],
                                    "page": {
                                       "size": 1,
                                       "number": 0,
                                       "totalElements": 1,
                                       "totalPages": 1
                                    }
                                 }
                            """))),
    @ApiResponse(
        responseCode = "401",
        description = "Authentication is required or the provided JWT is invalid or expired.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
  })
  public ResponseEntity<Page<TagDto>> getTags(
      @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.ASC)
          Pageable pageable) {
    return ResponseEntity.status(HttpStatus.OK).body(tagService.findAllTags(pageable));
  }

  @GetMapping("/{name}")
  @Operation(
      summary = "Get tag by name",
      description = "Retrieves a tag by its unique name. Requires JWT-based authentication.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Tag retrieved successfully.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = TagDto.class),
                examples =
                    @ExampleObject(
                        name = "Tag",
                        summary = "Successfully retrieved tag",
                        value =
                            """
                            {
                              "id": "204361af-efe6-4242-b1ce-b423c3875721",
                              "name": "sold",
                              "description": "The book is solds",
                              "color": "#4287f5"
                            }
                            """))),
    @ApiResponse(
        responseCode = "401",
        description = "Authentication is required or the provided JWT is invalid or expired.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class))),
    @ApiResponse(
        responseCode = "404",
        description = "No tag was found with the specified name.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
  })
  public ResponseEntity<TagDto> getTagByName(@PathVariable String name) {
    return ResponseEntity.status(HttpStatus.OK).body(tagService.findByName(name));
  }

  @Operation(
      summary = "Delete a tag",
      description =
          "Deletes an existing tag by its unique identifier. Requires JWT-based authentication.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Tag deleted successfully.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = TagDto.class))),
    @ApiResponse(
        responseCode = "401",
        description = "Authentication is required or the provided JWT is invalid or expired.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class))),
    @ApiResponse(
        responseCode = "404",
        description = "No tag was found with the specified name.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class)))
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable UUID id) {
    tagService.deleteById(id);
    return ResponseEntity.ok().build();
  }
}

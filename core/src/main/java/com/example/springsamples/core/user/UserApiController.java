package com.example.springsamples.core.user;

import com.openelements.spring.base.services.user.UserDto;
import com.openelements.spring.base.services.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.jspecify.annotations.NonNull;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(
    name = "Users REST API (JWT Authentication)",
    description =
        "Provides endpoints for managing users. All endpoints require JWT-based authentication.")
@SecurityRequirement(name = "JWT Authentication")
public class UserApiController {
  private final UserService service;

  public UserApiController(@NonNull UserService service) {
    this.service = service;
  }

  @GetMapping("/me")
  @Operation(
      summary = "Get current user",
      description =
          "Retrieves information about the currently authenticated user based on the provided JWT. Requires JWT-based authentication.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Current user retrieved successfully.",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = UserDto.class),
                examples =
                    @ExampleObject(
                        name = "CurrentUser",
                        summary = "Successfully retrieved current user",
                        value =
                            """
                                {
                                  "id": "2dddc6a7-a4be-4aa5-9ef0-0fe3213caa99",
                                  "name": "John Doe",
                                  "email": "john@open-elements.com",
                                  "avatarUrl": "https://open-elements.com/team/hendrik.jpg",
                                  "createdAt": "2026-12-20T20:19:23.196027Z",
                                  "updatedAt": "2026-12-20T20:19:23.196084Z"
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
  public ResponseEntity<UserDto> getCurrentUser() {
    return ResponseEntity.ok(service.getCurrentUser());
  }
}

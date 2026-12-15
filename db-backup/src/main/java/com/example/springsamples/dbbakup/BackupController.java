package com.example.springsamples.dbbakup;

import com.openelements.spring.base.services.dbbackup.BackupDownload;
import com.openelements.spring.base.services.dbbackup.BackupJob;
import com.openelements.spring.base.services.dbbackup.BackupMetadata;
import com.openelements.spring.base.services.dbbackup.BackupTriggerResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.util.List;

/**
 * REST controller for database backups.
 *
 */
@RestController
@RequestMapping("/api/backups")
@Tag(
    name = "DB Backup",
    description =
        "Triggers, lists and downloads PostgreSQL backups through the db-backup-service sidecar")
public class BackupController {
  private final BackupService backupService;

  public BackupController(BackupService backupService) {
    this.backupService = backupService;
  }

  /**
   * Returns health and metadata of the sidecar.
   */
  @GetMapping("/service")
  @Operation(
      summary = "Sidecar status",
      description =
          "Checks the sidecar's health probe and returns its version, pg_dump version, retention,"
              + " backup interval and the age of the last successful backup.")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Status returned")})
  public Status getStatus() {
    return backupService.getStatus();
  }

  /**
   * Triggers an on-demand backup.
   *
   * @return {@code 202} with the new job, or {@code 409} with the job that is already running
   */
  @PostMapping
  @Operation(
      summary = "Trigger a backup",
      description =
          "Starts a new backup. The sidecar runs at most one backup at a time: if one is already"
              + " running, the response is 409 and `job` is the running job, so its `jobId` can be"
              + " polled.")
  @ApiResponses({
      @ApiResponse(responseCode = "202", description = "New backup job enqueued"),
      @ApiResponse(responseCode = "409", description = "A backup is already running"),
      @ApiResponse(
          responseCode = "502",
          description = "Sidecar not reachable or rejected the token",
          content =
          @Content(
              mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
              schema = @Schema(implementation = ProblemDetail.class)))
  })
  public ResponseEntity<BackupTriggerResult> triggerBackup() {
    final BackupTriggerResult result = backupService.triggerBackup();
    final HttpStatus status = result.alreadyRunning() ? HttpStatus.CONFLICT : HttpStatus.ACCEPTED;
    return ResponseEntity.status(status).body(result);
  }

  /**
   * Returns the state of a backup job.
   *
   * @param jobId the job id returned when the backup was triggered
   * @return the job snapshot
   */
  @GetMapping("/jobs/{jobId}")
  @Operation(
      summary = "Get job status",
      description =
          "Returns the state of a backup job: queued, running, succeeded or failed. The sidecar"
              + " keeps jobs in memory only, so they are lost when it restarts.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Job found"),
      @ApiResponse(
          responseCode = "404",
          description = "Unknown job",
          content =
          @Content(
              mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
              schema = @Schema(implementation = ProblemDetail.class)))
  })
  public BackupJob getJob(
      @Parameter(description = "Job id", example = "9b7c4a8e-1f2d-4c3b-8a9e-0d1c2b3a4f5e")
      @PathVariable
      String jobId) {
    return backupService.getJob(jobId);
  }

  /**
   * Lists all available backups.
   *
   * @return backup metadata, newest first
   */
  @GetMapping
  @Operation(summary = "List backups", description = "Lists all available backups, newest first.")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "Backups listed")})
  public List<BackupMetadata> listBackups() {
    return backupService.listBackups();
  }

  /**
   * Returns metadata of the newest successful backup.
   *
   * @return the latest backup's metadata
   */
  @GetMapping("/latest")
  @Operation(
      summary = "Latest backup",
      description = "Returns the metadata of the newest successful backup.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Latest backup found"),
      @ApiResponse(
          responseCode = "404",
          description = "No successful backup yet",
          content =
          @Content(
              mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
              schema = @Schema(implementation = ProblemDetail.class)))
  })
  public BackupMetadata getLatestBackup() {
    return backupService.getLatestBackup();
  }

  /**
   * Downloads the newest successful backup.
   *
   * @return the gzipped SQL dump
   */
  @GetMapping("/latest/download")
  @Operation(
      summary = "Download latest backup",
      description = "Streams the newest successful backup as a gzipped plain-SQL dump.")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "Backup streamed",
          content =
          @Content(
              mediaType = "application/gzip",
              schema = @Schema(type = "string", format = "binary"))),
      @ApiResponse(
          responseCode = "404",
          description = "No successful backup yet",
          content =
          @Content(
              mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
              schema = @Schema(implementation = ProblemDetail.class)))
  })
  public ResponseEntity<StreamingResponseBody> downloadLatestBackup() {
    return stream(backupService.downloadLatestBackup(), "latest-backup.sql.gz");
  }

  /**
   * Downloads one backup.
   *
   * @param id the backup id, as listed by {@code GET /api/backups}
   * @return the gzipped SQL dump
   */
  @GetMapping("/{id}/download")
  @Operation(
      summary = "Download a backup",
      description = "Streams one backup as a gzipped plain-SQL dump.")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "Backup streamed",
          content =
          @Content(
              mediaType = "application/gzip",
              schema = @Schema(type = "string", format = "binary"))),
      @ApiResponse(
          responseCode = "404",
          description = "Backup not found",
          content =
          @Content(
              mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
              schema = @Schema(implementation = ProblemDetail.class)))
  })
  public ResponseEntity<StreamingResponseBody> downloadBackup(
      @Parameter(description = "Backup id", example = "backup_20261215T010000Z.sql.gz")
      @PathVariable
      String id) {
    return stream(backupService.downloadBackup(id), id);
  }

  /**
   * Pipes the sidecar's stream straight to the client, without buffering the dump in memory. The
   * {@link BackupDownload} is closed once the copy is done, which releases the sidecar connection.
   */
  private static ResponseEntity<StreamingResponseBody> stream(BackupDownload download, String filename) {
    final MediaType GZIP = MediaType.parseMediaType("application/gzip");
    final StreamingResponseBody body =
        out -> {
          try (download) {
            download.stream().transferTo(out);
          }
        };

    final ResponseEntity.BodyBuilder response =
        ResponseEntity.ok()
            .contentType(GZIP)
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(filename).build().toString());
    if (download.sizeBytes() >= 0) {
      response.contentLength(download.sizeBytes());
    }
    return response.body(body);
  }
}

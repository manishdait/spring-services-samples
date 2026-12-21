package com.example.springsamples.dbbakup;

import com.openelements.spring.base.problem.ProblemException;
import com.openelements.spring.base.problem.StandardProblemType;
import com.openelements.spring.base.services.dbbackup.BackupDownload;
import com.openelements.spring.base.services.dbbackup.BackupJob;
import com.openelements.spring.base.services.dbbackup.BackupMetadata;
import com.openelements.spring.base.services.dbbackup.BackupTriggerResult;
import com.openelements.spring.base.services.dbbackup.DbBackupClient;
import com.openelements.spring.base.services.dbbackup.DbBackupException;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.stereotype.Service;

/**
 * Wrapper arounf the library's {@link DbBackupClient}.
 *
 * <p>The client is autoconfigured by {@code spring-services-dbbackup} once {@code
 * openelements.db-backup.enabled=true} is set.
 */
@Service
public class BackupService {
  private final DbBackupClient client;

  public BackupService(DbBackupClient client) {
    this.client = client;
  }

  /** Get Health and {@code /info} metadata (unauthenticated endpoint) */
  public StatusDto getStatus() {
    if (!client.isHealthy()) {
      return new StatusDto(false, null);
    }

    return new StatusDto(true, client.getInfo());
  }

  /** Starts a new backup job or returns the job that is already running. */
  public BackupTriggerResult triggerBackup() {
    return call(() -> client.triggerBackup());
  }

  /** Get current state of a backup job. */
  public BackupJob getJob(String jobId) {
    return call(() -> client.getJob(jobId))
        .orElseThrow(
            () -> new ProblemException(StandardProblemType.NOT_FOUND, "No backup job " + jobId));
  }

  /** Get all available backups new first. */
  public List<BackupMetadata> listBackups() {
    return call(client::listBackups);
  }

  /** Metadata of the new successful backup. */
  public BackupMetadata getLatestBackup() {
    return call(() -> client.getLatestBackup())
        .orElseThrow(
            () -> new ProblemException(StandardProblemType.NOT_FOUND, "No backup available yet"));
  }

  /**
   * Opens the download stream of one backup. The caller must close the returned {@link
   * BackupDownload}, it holds the HTTP connection to the sidecar.
   */
  public BackupDownload downloadBackup(String id) {
    return download(() -> client.downloadBackup(id), "No backup " + id);
  }

  /** Opens the download stream of the newest successful backup. */
  public BackupDownload downloadLatestBackup() {
    return download(() -> client.downloadLatestBackup(), "No backup available yet");
  }

  // helper
  private BackupDownload download(Supplier<BackupDownload> action, String notFoundDetail) {
    try {
      return action.get();
    } catch (DbBackupException e) {
      if (e.getMessage() != null && e.getMessage().startsWith("Backup not found")) {
        throw new ProblemException(StandardProblemType.NOT_FOUND, notFoundDetail);
      }
      throw new ProblemException(
          StandardProblemType.BAD_GATEWAY, "db-backup-service is not reachable");
    }
  }

  private static <T> T call(Supplier<T> action) {
    try {
      return action.get();
    } catch (DbBackupException e) {
      throw new ProblemException(StandardProblemType.BAD_GATEWAY, e.getMessage());
    } catch (RuntimeException e) {
      throw new ProblemException(
          StandardProblemType.BAD_GATEWAY, "db-backup-service is not reachable");
    }
  }
}

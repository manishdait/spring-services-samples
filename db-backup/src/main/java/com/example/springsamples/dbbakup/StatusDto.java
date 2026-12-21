package com.example.springsamples.dbbakup;

import com.openelements.spring.base.services.dbbackup.BackupServiceInfo;
import org.jspecify.annotations.Nullable;

/**
 * Dto representing health and metadata of the db-backup-service.
 *
 * @param healthy {@code true} when the sidecar's {@code /health} probe answers {@code 2xx}
 * @param info the sidecar's {@code /info} metadata, or {@code null} when it is not healthy
 */
public record StatusDto(boolean healthy, @Nullable BackupServiceInfo info) {}

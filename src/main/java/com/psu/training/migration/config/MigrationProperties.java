package com.psu.training.migration.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Migration configuration properties.
 * Controls LEGACY vs LIVE mode behavior.
 */
@ConfigurationProperties(prefix = "migration")
@Data
public class MigrationProperties {

    /**
     * Migration mode: LEGACY or LIVE
     */
    private MigrationMode mode = MigrationMode.LEGACY;

    /**
     * Enable/disable migration on startup
     */
    private boolean enabled = false;

    /**
     * Path to Excel file(s) for migration
     */
    private String excelFilePath;

    private LegacyConfig legacy = new LegacyConfig();
    private LiveConfig live = new LiveConfig();

    public enum MigrationMode {
        LEGACY, // Archival migration - permissive
        LIVE // New data entry - strict validation
    }

    @Data
    public static class LegacyConfig {
        private String sourceSystem = "FOXPRO";
        private String batchId = "FOXPRO_2026_BATCH_001";
        private String migratedBy = "SYSTEM";
        private boolean allowNullValues = true;
        private boolean logWarningsOnly = true;
    }

    @Data
    public static class LiveConfig {
        private boolean enforceMandatoryFields = true;
        private boolean enforceForeignKeys = true;
    }

    public boolean isLegacyMode() {
        return mode == MigrationMode.LEGACY;
    }

    public boolean isLiveMode() {
        return mode == MigrationMode.LIVE;
    }
}

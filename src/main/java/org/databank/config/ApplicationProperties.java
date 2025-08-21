package org.databank.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class ApplicationProperties {
    private ExportProperties export = new ExportProperties();
    private UserProperties user = new UserProperties();
    private ImportProperties importConfig = new ImportProperties(); // Note: 'import' is a keyword, so use 'importConfig'
    private DataQualityProperties dataQuality = new DataQualityProperties();
    private RateLimitProperties rateLimit = new RateLimitProperties();

    @Data
    public static class ExportProperties {
        private int maxRecordsPerRequest = 10000;
        private int tempFileRetentionHours = 24;
        private String tempDirectory = System.getProperty("java.io.tmpdir") + "/databank-exports";
    }

    @Data
    public static class UserProperties {
        private int defaultExportLimit = 1000;
        private int defaultEnrichmentCredits = 100;
    }

    @Data
    public static class ImportProperties {
        private long maxFileSize = 52428800L; // 50MB in bytes
        private int maxRecordsPerImport = 500000;
        private int batchSize = 1000;
        private boolean asyncProcessing = true;
        private int cleanupOldJobsDays = 30;
        private String allowedFileTypes = "csv,xlsx";
        private int progressCacheTtl = 3600; // 1 hour in seconds
        private String tempDirectory = System.getProperty("java.io.tmpdir") + "/databank-imports";
        private ValidationProperties validation = new ValidationProperties();

        @Data
        public static class ValidationProperties {
            private String requiredFields = "firstName,lastName,companyName";
            private int maxErrorsPerFile = 1000;
        }
    }

    @Data
    public static class DataQualityProperties {
        private double minScoreThreshold = 0.6;
        private double autoEnrichThreshold = 0.8;
    }

    @Data
    public static class RateLimitProperties {
        private int requestsPerMinute = 100;
        private int burstCapacity = 200;
    }
}

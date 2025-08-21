
package org.databank.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.databank.config.ApplicationProperties;
import org.databank.dto.*;
import org.databank.entity.*;
import org.databank.exception.ResourceNotFoundException;
import org.databank.repository.*;
import org.databank.service.CsvImportService;
import org.databank.service.ListService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CsvImportServiceImpl implements CsvImportService {

    private final UserRepository userRepository;
    private final PersonRepository personRepository;
    private final CompanyRepository companyRepository;
    private final LocationRepository locationRepository;
    private final ImportJobRepository importJobRepository;
    private final ListService listService;
    private final ApplicationProperties applicationProperties;
    private final ObjectMapper objectMapper;

    // In-memory cache for import progress tracking
    private final Map<String, ImportProgressDto> progressCache = new ConcurrentHashMap<>();


    @Override
    @Transactional
    public CsvImportResponse importPeopleFromCsvWithFormat(MultipartFile file, CsvImportRequest request, String userEmail, String format) {
        log.info("Starting {} format CSV import for user: {} with file: {}", format, userEmail, file.getOriginalFilename());

        // Validate file
        validateCsvFile(file);

        // Get user
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        // Generate import ID
        String importId = UUID.randomUUID().toString();

        // Create import job
        ImportJob importJob = ImportJob.builder()
                .importId(importId)
                .user(user)
                .fileName(file.getOriginalFilename())
                .fileSize(file.getSize())
                .listName(request.getListName())
                .status(ImportJob.ImportStatus.PROCESSING)
                .importSettings(buildImportSettings(request))
                .build();

        importJob = importJobRepository.save(importJob);

        // Initialize progress tracking
        progressCache.put(importId, ImportProgressDto.builder()
                .importId(importId)
                .currentPhase("PARSING")
                .totalRows(0L)
                .processedRows(0L)
                .progressPercentage(0.0)
                .lastUpdated(LocalDateTime.now())
                .currentOperation("Parsing CSV file...")
                .build());

        // Start async processing with specific format
        processImportAsyncWithFormat(file, request, importJob, userEmail, format);

        log.info("{} format CSV import initiated with ID: {}", format, importId);

        return CsvImportResponse.builder()
                .importId(importId)
                .fileName(file.getOriginalFilename())
                .status("PROCESSING")
                .startedAt(LocalDateTime.now())
                .listName(request.getListName())
                .build();
    }

    @Override
    @Transactional
    public CsvImportResponse importPeopleFromCsv(MultipartFile file, CsvImportRequest request, String userEmail) {
        log.info("Starting CSV import for user: {} with file: {}", userEmail, file.getOriginalFilename());

        // Validate file
        validateCsvFile(file);

        // Get user
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        // Generate import ID
        String importId = UUID.randomUUID().toString();

        // Create import job
        ImportJob importJob = ImportJob.builder()
                .importId(importId)
                .user(user)
                .fileName(file.getOriginalFilename())
                .fileSize(file.getSize())
                .listName(request.getListName())
                .status(ImportJob.ImportStatus.PROCESSING)
                .importSettings(buildImportSettings(request))
                .build();

        importJob = importJobRepository.save(importJob);

        // Initialize progress tracking
        progressCache.put(importId, ImportProgressDto.builder()
                .importId(importId)
                .currentPhase("PARSING")
                .totalRows(0L)
                .processedRows(0L)
                .progressPercentage(0.0)
                .lastUpdated(LocalDateTime.now())
                .currentOperation("Parsing CSV file...")
                .build());

        // Start async processing
        processImportAsync(file, request, importJob, userEmail);

        log.info("CSV import initiated with ID: {}", importId);

        return CsvImportResponse.builder()
                .importId(importId)
                .fileName(file.getOriginalFilename())
                .status("PROCESSING")
                .startedAt(LocalDateTime.now())
                .listName(request.getListName())
                .build();
    }

    @Async("csvImportExecutor")
    @Transactional
    public void processImportAsyncWithFormat(MultipartFile file, CsvImportRequest request, ImportJob importJob, String userEmail, String format) {
        String importId = importJob.getImportId();
        List<ImportErrorDto> errors = new ArrayList<>();

        ImportStatsDto stats = ImportStatsDto.builder()
                .newPeopleCreated(0L)
                .existingPeopleUpdated(0L)
                .newCompaniesCreated(0L)
                .existingCompaniesLinked(0L)
                .newLocationsCreated(0L)
                .existingLocationsLinked(0L)
                .emailsValidated(0L)
                .phonesFormatted(0L)
                .duplicatesFound(0L)
                .enrichmentAttempts(0L)
                .build();

        try {
            log.info("Processing {} format CSV import asynchronously: {}", format, importId);

            // Update progress - parsing
            updateProgress(importId, "PARSING", 0L, 0L, 5.0, "Parsing CSV file...");

            // Parse CSV based on format
            List<CsvRowDto> rows;
            if ("AIDA".equalsIgnoreCase(format)) {
                rows = parseAidaCsv(file);
            } else if ("APOLLO".equalsIgnoreCase(format)) {
                rows = parseApolloCsv(file);
            } else {
                throw new IllegalArgumentException("Unsupported format: " + format);
            }

            // Update total rows
            importJob.setTotalRows((long) rows.size());
            importJobRepository.save(importJob);

            updateProgress(importId, "VALIDATING", (long) rows.size(), 0L, 10.0, "Validating data...");

            // Validate rows
            List<CsvRowDto> validRows = validateRows(rows, errors, request);

            updateProgress(importId, "PROCESSING", (long) rows.size(), 0L, 20.0, "Processing valid records...");

            // Process valid rows
            ProcessResult result = processValidRows(validRows, request, userEmail, importId, stats);

            updateProgress(importId, "CREATING_LIST", (long) rows.size(), (long) validRows.size(), 90.0, "Creating list...");

            // Create list with imported people
            createListWithPeople(result.getPersonIds(), request, userEmail);

            // Update final status
            importJob.setProcessedRows((long) rows.size());
            importJob.setSuccessfulRows((long) result.getPersonIds().size());
            importJob.setErrorRows((long) errors.size());
            importJob.setSkippedRows((long) (rows.size() - validRows.size()));
            importJob.setErrorsJson(serializeErrors(errors));
            importJob.setStatus(ImportJob.ImportStatus.COMPLETED);
            importJob.setCompletedAt(LocalDateTime.now());
            importJobRepository.save(importJob);

            updateProgress(importId, "COMPLETED", (long) rows.size(), (long) rows.size(), 100.0, "Import completed successfully");

            log.info("{} format CSV import completed successfully: {} - {} records processed", format, importId, rows.size());

        } catch (Exception e) {
            log.error("{} format CSV import failed: {} - {}", format, importId, e.getMessage(), e);

            // Update job status to failed
            importJob.setStatus(ImportJob.ImportStatus.FAILED);
            importJob.setErrorMessage(e.getMessage());
            importJob.setErrorsJson(serializeErrors(errors));
            importJob.setCompletedAt(LocalDateTime.now());
            importJobRepository.save(importJob);

            // Update progress cache
            updateProgress(importId, "FAILED", 0L, 0L, 0.0, "Import failed: " + e.getMessage());
        }
    }

    @Async("csvImportExecutor")
    @Transactional
    public void processImportAsync(MultipartFile file, CsvImportRequest request, ImportJob importJob, String userEmail) {
        String importId = importJob.getImportId();
        List<ImportErrorDto> errors = new ArrayList<>();

        // FIXED: Initialize ImportStatsDto with default values
        ImportStatsDto stats = ImportStatsDto.builder()
                .newPeopleCreated(0L)
                .existingPeopleUpdated(0L)
                .newCompaniesCreated(0L)
                .existingCompaniesLinked(0L)
                .newLocationsCreated(0L)
                .existingLocationsLinked(0L)
                .emailsValidated(0L)
                .phonesFormatted(0L)
                .duplicatesFound(0L)
                .enrichmentAttempts(0L)
                .build();

        try {
            log.info("Processing CSV import asynchronously: {}", importId);

            // Update progress - parsing
            updateProgress(importId, "PARSING", 0L, 0L, 5.0, "Parsing CSV file...");

            // Parse CSV
            List<CsvRowDto> rows = parseCsvFile(file);

            // Update total rows
            importJob.setTotalRows((long) rows.size());
            importJobRepository.save(importJob);

            updateProgress(importId, "VALIDATING", (long) rows.size(), 0L, 10.0, "Validating data...");

            // Validate rows
            List<CsvRowDto> validRows = validateRows(rows, errors, request);

            updateProgress(importId, "PROCESSING", (long) rows.size(), 0L, 20.0, "Processing valid records...");

            // Process valid rows
            ProcessResult result = processValidRows(validRows, request, userEmail, importId, stats);

            updateProgress(importId, "CREATING_LIST", (long) rows.size(), (long) validRows.size(), 90.0, "Creating list...");

            // Create list with imported people
            createListWithPeople(result.getPersonIds(), request, userEmail);

            // Update final status
            importJob.setProcessedRows((long) rows.size());
            importJob.setSuccessfulRows((long) result.getPersonIds().size());
            importJob.setErrorRows((long) errors.size());
            importJob.setSkippedRows((long) (rows.size() - validRows.size()));
            importJob.setErrorsJson(serializeErrors(errors));
            importJob.setStatus(ImportJob.ImportStatus.COMPLETED);
            importJob.setCompletedAt(LocalDateTime.now());
            importJobRepository.save(importJob);

            updateProgress(importId, "COMPLETED", (long) rows.size(), (long) rows.size(), 100.0, "Import completed successfully");

            log.info("CSV import completed successfully: {} - {} records processed", importId, rows.size());

        } catch (Exception e) {
            log.error("CSV import failed: {} - {}", importId, e.getMessage(), e);

            // Update job status to failed
            importJob.setStatus(ImportJob.ImportStatus.FAILED);
            importJob.setErrorMessage(e.getMessage());
            importJob.setErrorsJson(serializeErrors(errors));
            importJob.setCompletedAt(LocalDateTime.now());
            importJobRepository.save(importJob);

            // Update progress cache
            updateProgress(importId, "FAILED", 0L, 0L, 0.0, "Import failed: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ImportProgressDto getImportProgress(String importId) {
        return progressCache.getOrDefault(importId, ImportProgressDto.builder()
                .importId(importId)
                .currentPhase("NOT_FOUND")
                .progressPercentage(0.0)
                .lastUpdated(LocalDateTime.now())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public CsvImportResponse getImportResult(String importId) {
        ImportJob importJob = importJobRepository.findByImportId(importId)
                .orElseThrow(() -> new ResourceNotFoundException("Import job", "importId", importId));

        return mapToImportResponse(importJob);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CsvImportResponse> getImportHistory(String userEmail, int page, int size) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        var pageable = org.springframework.data.domain.PageRequest.of(page, size);
        var importPage = importJobRepository.findByUserOrderByStartedAtDesc(user, pageable);

        List<CsvImportResponse> imports = importPage.getContent().stream()
                .map(this::mapToImportResponse)
                .collect(Collectors.toList());

        return PagedResponse.<CsvImportResponse>builder()
                .content(imports)
                .page(importPage.getNumber())
                .size(importPage.getSize())
                .totalElements(importPage.getTotalElements())
                .totalPages(importPage.getTotalPages())
                .first(importPage.isFirst())
                .last(importPage.isLast())
                .empty(importPage.isEmpty())
                .numberOfElements(importPage.getNumberOfElements())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CsvImportResponse> getAllImportHistory(int page, int size) {
        var pageable = org.springframework.data.domain.PageRequest.of(page, size);
        var importPage = importJobRepository.findAllByOrderByStartedAtDesc(pageable);

        List<CsvImportResponse> imports = importPage.getContent().stream()
                .map(this::mapToImportResponse)
                .collect(Collectors.toList());

        return PagedResponse.<CsvImportResponse>builder()
                .content(imports)
                .page(importPage.getNumber())
                .size(importPage.getSize())
                .totalElements(importPage.getTotalElements())
                .totalPages(importPage.getTotalPages())
                .first(importPage.isFirst())
                .last(importPage.isLast())
                .empty(importPage.isEmpty())
                .numberOfElements(importPage.getNumberOfElements())
                .build();
    }

    @Override
    @Transactional
    public void cancelImport(String importId, String userEmail) {
        ImportJob importJob = importJobRepository.findByImportId(importId)
                .orElseThrow(() -> new ResourceNotFoundException("Import job", "importId", importId));

        // Verify user ownership (unless admin)
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        if (!user.isAdmin() && !importJob.getUser().getEmail().equals(userEmail)) {
            throw new SecurityException("Access denied to import job");
        }

        if (importJob.getStatus() == ImportJob.ImportStatus.PROCESSING) {
            importJob.setStatus(ImportJob.ImportStatus.FAILED);
            importJob.setErrorMessage("Import cancelled by user");
            importJob.setCompletedAt(LocalDateTime.now());
            importJobRepository.save(importJob);

            // Update progress cache
            progressCache.remove(importId);

            log.info("Import job cancelled: {}", importId);
        }
    }

    @Override
    public CsvValidationResponse validateCsvFile(MultipartFile file) {
        log.info("Validating CSV file: {}", file.getOriginalFilename());

        try {
            // Check file size
            if (file.getSize() > applicationProperties.getImportConfig().getMaxFileSize()) {
                return CsvValidationResponse.builder()
                        .isValid(false)
                        .errorMessage("File size exceeds maximum allowed size")
                        .fileSizeBytes(file.getSize())
                        .build();
            }

            // Check file type
            String filename = file.getOriginalFilename();
            if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
                return CsvValidationResponse.builder()
                        .isValid(false)
                        .errorMessage("Only CSV files are supported")
                        .fileSizeBytes(file.getSize())
                        .build();
            }

            // Parse and validate structure
            List<String> detectedColumns = new ArrayList<>();
            int estimatedRows = 0;
            List<String> warnings = new ArrayList<>();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

                CSVParser csvParser = CSVFormat.DEFAULT
                        .withFirstRecordAsHeader()
                        .withIgnoreHeaderCase()
                        .withTrim()
                        .parse(reader);

                // Get headers
                detectedColumns.addAll(csvParser.getHeaderNames());

                // Count rows (sample first 1000 for estimation)
                for (CSVRecord record : csvParser) {
                    estimatedRows++;
                    if (estimatedRows >= 1000) {
                        warnings.add("File contains more than 1000 rows - estimation based on sample");
                        break;
                    }
                }

                // Check for required columns
                List<String> requiredFields = Arrays.asList(
                        applicationProperties.getImportConfig().getValidation().getRequiredFields().split(",")
                );

                List<String> missingFields = requiredFields.stream()
                        .filter(field -> detectedColumns.stream()
                                .noneMatch(col -> col.toLowerCase().contains(field.toLowerCase())))
                        .collect(Collectors.toList());

                if (!missingFields.isEmpty()) {
                    warnings.add("Missing recommended fields: " + String.join(", ", missingFields));
                }

                return CsvValidationResponse.builder()
                        .isValid(true)
                        .detectedColumns(detectedColumns)
                        .estimatedRows(estimatedRows)
                        .fileSizeBytes(file.getSize())
                        .warnings(warnings)
                        .build();
            }

        } catch (IOException e) {
            log.error("Error validating CSV file: {}", e.getMessage());
            return CsvValidationResponse.builder()
                    .isValid(false)
                    .errorMessage("Error reading CSV file: " + e.getMessage())
                    .fileSizeBytes(file.getSize())
                    .build();
        }
    }

    @Override
    public CsvColumnMappingDto getSupportedColumns() {
        Map<String, List<String>> supportedMappings = new HashMap<>();

        // Person fields
        supportedMappings.put("firstName", Arrays.asList("first_name", "firstname", "first", "given_name"));
        supportedMappings.put("lastName", Arrays.asList("last_name", "lastname", "last", "surname", "family_name"));
        supportedMappings.put("title", Arrays.asList("title", "job_title", "position", "role"));
        supportedMappings.put("email", Arrays.asList("email", "email_address", "work_email", "primary_email"));
        supportedMappings.put("phone", Arrays.asList("phone", "phone_number", "mobile", "cell", "work_phone"));
        supportedMappings.put("linkedin", Arrays.asList("linkedin", "linkedin_url", "linkedin_profile"));

        // Company fields
        supportedMappings.put("company", Arrays.asList("company", "company_name", "organization", "employer"));
        supportedMappings.put("industry", Arrays.asList("industry", "sector", "business_type"));
        supportedMappings.put("website", Arrays.asList("website", "company_website", "url", "web_site"));

        // Location fields
        supportedMappings.put("city", Arrays.asList("city", "location_city", "work_city"));
        supportedMappings.put("state", Arrays.asList("state", "province", "region", "location_state"));
        supportedMappings.put("country", Arrays.asList("country", "nation", "location_country"));

        return CsvColumnMappingDto.builder()
                .supportedMappings(supportedMappings)
                .requiredFields(Arrays.asList("firstName", "lastName", "company"))
                .recommendedFields(Arrays.asList("email", "title", "city", "country"))
                .optionalFields(Arrays.asList("phone", "linkedin", "industry", "website"))
                .build();
    }

    // Private helper methods

    private List<CsvRowDto> parseAidaCsv(MultipartFile file) throws IOException {
        List<CsvRowDto> rows = new ArrayList<>();
        AidaCompanyData lastCompanyData = new AidaCompanyData();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            CSVParser csvParser = CSVFormat.DEFAULT
                    .withFirstRecordAsHeader()
                    .withIgnoreHeaderCase()
                    .withTrim()
                    .parse(reader);

            // Log headers for debugging
            log.debug("AIDA CSV Headers: {}", csvParser.getHeaderNames());

            int rowNumber = 1;
            for (CSVRecord record : csvParser) {
                CsvRowDto row = mapAidaRecordToDto(record, rowNumber++, lastCompanyData);
                rows.add(row);
            }
        }

        log.info("Parsed {} rows from AIDA format CSV file", rows.size());
        return rows;
    }

    private List<CsvRowDto> parseApolloCsv(MultipartFile file) throws IOException {
        List<CsvRowDto> rows = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            CSVParser csvParser = CSVFormat.DEFAULT
                    .withFirstRecordAsHeader()
                    .withIgnoreHeaderCase()
                    .withTrim()
                    .parse(reader);

            int rowNumber = 1;
            for (CSVRecord record : csvParser) {
                CsvRowDto row = mapApolloRecordToDto(record, rowNumber++);
                rows.add(row);
            }
        }

        log.info("Parsed {} rows from Apollo format CSV file", rows.size());
        return rows;
    }

    private static class AidaCompanyData {
        String companyName;
        String industry;
        String companyLinkedin;
        String companyWebsite;
        Integer employeeCount;
        BigDecimal revenue;
        String vatNumber;
        String companyEmail;
        String companyPhone;
        LocalDate lastBalanceSheetDate;
        String state;
        String country;
    }

    private CsvRowDto mapAidaRecordToDto(CSVRecord record, int rowNumber, AidaCompanyData lastCompanyData) {
        CsvRowDto row = CsvRowDto.builder()
                .rowNumber(rowNumber)
                .isValid(true)
                .build();

        // Company information - use carry-forward logic for empty fields
        String companyName = getFieldValue(record, "company");
        if (companyName != null && !companyName.trim().isEmpty()) {
            // New company data found - update lastCompanyData
            lastCompanyData.companyName = companyName;
            lastCompanyData.state = getFieldValue(record, "Province");
            lastCompanyData.industry = getFieldValue(record, "Industry");
            lastCompanyData.companyWebsite = getFieldValue(record, "URL");
            lastCompanyData.companyLinkedin = getFieldValue(record, "Company Linkedin URL");
            lastCompanyData.companyEmail = getFieldValue(record, "Company EMAIL");
            lastCompanyData.companyPhone = getFieldValue(record, "Company Phone Number");
            lastCompanyData.vatNumber = getFieldValue(record, "Partita IVA");
            lastCompanyData.country = "Italy";
        } else if (lastCompanyData.companyName == null) {
            // First row and no company data - this is an error
            log.error("AIDA Row {}: No company data found and no previous company to carry forward", rowNumber);
            row.setValid(false);
            return row;
        }
        
        // Use company data (either from current row or carried forward)
        row.setCompanyName(lastCompanyData.companyName);
        row.setIndustry(lastCompanyData.industry);
        row.setCompanyLinkedin(lastCompanyData.companyLinkedin);
        row.setCompanyWebsite(lastCompanyData.companyWebsite);
        
        log.debug("AIDA Row {}: Company='{}'", rowNumber, lastCompanyData.companyName);

        // Parse employee count and revenue only when new company data is found
        if (companyName != null && !companyName.trim().isEmpty()) {
            // Parse employee count from "Employees Registered"
            String employeeStr = getFieldValue(record, "Employees Registered");
            if (employeeStr != null && !employeeStr.equals("n.d.")) {
                try {
                    // Remove any non-numeric characters except commas and periods
                    String cleanEmployeeStr = employeeStr.replaceAll("[^0-9,.]", "");
                    if (!cleanEmployeeStr.isEmpty()) {
                        lastCompanyData.employeeCount = Integer.parseInt(cleanEmployeeStr.replace(",", ""));
                    }
                } catch (NumberFormatException e) {
                    log.debug("Could not parse employee count: {}", employeeStr);
                }
            }

            // Parse revenue - try to find revenue field by iterating through all possible names
            String revenueStr = null;
            
            // First try exact matches
            String[] revenueFieldNames = {
                "Revenue\nthousands EUR\nLast Year.",
                "Revenue thousands EUR Last Year.",
                "Revenue",
                "Revenue\nthousands EUR\nLast Year",
                "Revenue thousands EUR",
                "Revenue thousands"
            };
            
            for (String fieldName : revenueFieldNames) {
                revenueStr = getFieldValue(record, fieldName);
                if (revenueStr != null) {
                    log.debug("Found revenue using field name: '{}'", fieldName);
                    break;
                }
            }
            
            // If still not found, try to find any field containing "revenue"
            if (revenueStr == null) {
                for (String header : record.getParser().getHeaderNames()) {
                    if (header.toLowerCase().contains("revenue")) {
                        try {
                            revenueStr = record.get(header);
                            log.debug("Found revenue using header search: '{}' = '{}'", header, revenueStr);
                            break;
                        } catch (Exception e) {
                            // Continue searching
                        }
                    }
                }
            }
            if (revenueStr != null) {
                try {
                    // Remove quotes, commas, and any non-numeric chars except periods
                    String cleanRevenueStr = revenueStr.replace("\"", "").replace(",", "").replaceAll("[^0-9.]", "");
                    if (!cleanRevenueStr.isEmpty()) {
                        BigDecimal revenue = new BigDecimal(cleanRevenueStr).multiply(new BigDecimal("1000")); // Convert thousands to actual
                        lastCompanyData.revenue = revenue;
                        log.debug("AIDA Row {}: Parsed revenue: {} -> {}", rowNumber, revenueStr, revenue);
                    }
                } catch (NumberFormatException e) {
                    log.debug("Could not parse revenue: {}", revenueStr);
                }
            } else {
                log.debug("AIDA Row {}: No revenue field found", rowNumber);
            }

            // Parse last balance sheet date
            String balanceSheetStr = getFieldValue(record, "Last Balance Sheet Published");
            if (balanceSheetStr != null) {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    lastCompanyData.lastBalanceSheetDate = LocalDate.parse(balanceSheetStr, formatter);
                } catch (DateTimeParseException e) {
                    log.debug("Could not parse balance sheet date: {}", balanceSheetStr);
                }
            }
        }

        // Set company data (using carried forward values)
        row.setEmployeeCount(lastCompanyData.employeeCount);
        row.setRevenue(lastCompanyData.revenue);
        row.setVatNumber(lastCompanyData.vatNumber);
        row.setCompanyEmail(lastCompanyData.companyEmail);
        row.setCompanyPhone(lastCompanyData.companyPhone);
        row.setLastBalanceSheetDate(lastCompanyData.lastBalanceSheetDate);
        row.setState(lastCompanyData.state);
        row.setCountry(lastCompanyData.country);

        // Process person data directly from simplified fields
        String firstName = getFieldValue(record, "First Name");
        String lastName = getFieldValue(record, "Last Name");
        String title = getFieldValue(record, "Job Title");
        String linkedinUrl = getFieldValue(record, "Linkedin URL");
        String email = getFieldValue(record, "Email");
        String phone = getFieldValue(record, "Phone Number");
        String location = getFieldValue(record, "Location");
        
        log.debug("AIDA Row {}: Person data - firstName='{}', lastName='{}', email='{}'", 
                rowNumber, firstName, lastName, email);

        // Set the person data
        row.setFirstName(firstName);
        row.setLastName(lastName);
        row.setTitle(title);
        row.setLinkedinUrl(linkedinUrl);
        row.setPrimaryEmail(email);
        row.setPrimaryPhone(phone);
        if (location != null) {
            row.setCity(location);
        }

        log.debug("AIDA Row {} parsed: Company='{}', FirstName='{}', LastName='{}', Email='{}'", 
                rowNumber, row.getCompanyName(), firstName, lastName, email);

        return row;
    }

    private CsvRowDto mapApolloRecordToDto(CSVRecord record, int rowNumber) {
        CsvRowDto row = CsvRowDto.builder()
                .rowNumber(rowNumber)
                .isValid(true)
                .build();

        // Personal Details
        row.setFirstName(getFieldValue(record, "First Name"));
        row.setLastName(getFieldValue(record, "Last Name"));
        row.setTitle(getFieldValue(record, "Title"));
        row.setSeniority(getFieldValue(record, "Seniority"));
        
        // Parse departments as array
        String departmentsStr = getFieldValue(record, "Departments");
        if (departmentsStr != null) {
            row.setDepartments(new String[]{departmentsStr});
        }

        // Company Details
        row.setCompanyName(getFieldValue(record, "Company"));
        row.setPrimaryEmail(getFieldValue(record, "Email"));
        row.setEmailStatus(getFieldValue(record, "Email Status"));
        row.setMobilePhone(getFieldValue(record, "Mobile Phone"));
        row.setCorporatePhone(getFieldValue(record, "Corporate Phone"));
        row.setCompanyWebsite(getFieldValue(record, "Website"));
        row.setCompanyLinkedin(getFieldValue(record, "Company Linkedin Url"));
        row.setIndustry(getFieldValue(record, "Industry"));

        // Parse employee count
        String employeeStr = getFieldValue(record, "# Employees");
        if (employeeStr != null) {
            try {
                String cleanEmployeeStr = employeeStr.replaceAll("[^0-9]", "");
                if (!cleanEmployeeStr.isEmpty()) {
                    row.setEmployeeCount(Integer.parseInt(cleanEmployeeStr));
                }
            } catch (NumberFormatException e) {
                log.debug("Could not parse employee count: {}", employeeStr);
            }
        }

        // Social Details
        row.setLinkedinUrl(getFieldValue(record, "Person Linkedin Url"));
        row.setFacebookUrl(getFieldValue(record, "Facebook Url"));
        row.setTwitterUrl(getFieldValue(record, "Twitter Url"));

        // GEO Localisation
        row.setCity(getFieldValue(record, "City"));
        row.setState(getFieldValue(record, "State"));
        row.setCountry(getFieldValue(record, "Country"));
        row.setCompanyAddress(getFieldValue(record, "Company Address"));

        // Company Revenue
        String annualRevenueStr = getFieldValue(record, "Annual Revenue");
        if (annualRevenueStr != null) {
            try {
                String cleanRevenueStr = annualRevenueStr.replaceAll("[^0-9.]", "");
                if (!cleanRevenueStr.isEmpty()) {
                    row.setAnnualRevenue(new BigDecimal(cleanRevenueStr));
                }
            } catch (NumberFormatException e) {
                log.debug("Could not parse annual revenue: {}", annualRevenueStr);
            }
        }

        String totalFundingStr = getFieldValue(record, "Total Funding");
        if (totalFundingStr != null) {
            try {
                String cleanFundingStr = totalFundingStr.replaceAll("[^0-9.]", "");
                if (!cleanFundingStr.isEmpty()) {
                    row.setTotalFunding(new BigDecimal(cleanFundingStr));
                }
            } catch (NumberFormatException e) {
                log.debug("Could not parse total funding: {}", totalFundingStr);
            }
        }

        String latestFundingStr = getFieldValue(record, "Latest Funding");
        if (latestFundingStr != null) {
            try {
                String cleanFundingStr = latestFundingStr.replaceAll("[^0-9.]", "");
                if (!cleanFundingStr.isEmpty()) {
                    row.setLatestFunding(new BigDecimal(cleanFundingStr));
                }
            } catch (NumberFormatException e) {
                log.debug("Could not parse latest funding: {}", latestFundingStr);
            }
        }

        String latestFundingAmountStr = getFieldValue(record, "Latest Funding Amount");
        if (latestFundingAmountStr != null) {
            try {
                String cleanAmountStr = latestFundingAmountStr.replaceAll("[^0-9.]", "");
                if (!cleanAmountStr.isEmpty()) {
                    row.setLatestFundingAmount(new BigDecimal(cleanAmountStr));
                }
            } catch (NumberFormatException e) {
                log.debug("Could not parse latest funding amount: {}", latestFundingAmountStr);
            }
        }

        // Parse last raised date
        String lastRaisedStr = getFieldValue(record, "Last Raised At");
        if (lastRaisedStr != null) {
            try {
                // Try different date formats
                DateTimeFormatter[] formatters = {
                    DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                    DateTimeFormatter.ofPattern("MM/dd/yyyy"),
                    DateTimeFormatter.ofPattern("dd/MM/yyyy")
                };
                
                for (DateTimeFormatter formatter : formatters) {
                    try {
                        row.setLastRaisedAt(LocalDate.parse(lastRaisedStr, formatter));
                        break;
                    } catch (DateTimeParseException e) {
                        // Try next format
                    }
                }
            } catch (Exception e) {
                log.debug("Could not parse last raised date: {}", lastRaisedStr);
            }
        }

        // Additional fields
        row.setSeoDescription(getFieldValue(record, "SEO Description"));
        
        // Parse technologies as array
        String technologiesStr = getFieldValue(record, "Technologies");
        if (technologiesStr != null) {
            row.setTechnologies(technologiesStr.split(","));
        }

        log.debug("Apollo Row {} parsed: Company='{}', FirstName='{}', LastName='{}', Email='{}'", 
                rowNumber, row.getCompanyName(), row.getFirstName(), row.getLastName(), row.getPrimaryEmail());

        return row;
    }

    private List<CsvRowDto> parseCsvFile(MultipartFile file) throws IOException {
        List<CsvRowDto> rows = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            CSVParser csvParser = CSVFormat.DEFAULT
                    .withFirstRecordAsHeader()
                    .withIgnoreHeaderCase()
                    .withTrim()
                    .parse(reader);

            int rowNumber = 1;
            for (CSVRecord record : csvParser) {
                CsvRowDto row = mapCsvRecordToDto(record, rowNumber++);
                rows.add(row);
            }
        }

        log.info("Parsed {} rows from CSV file", rows.size());
        return rows;
    }

    private CsvRowDto mapCsvRecordToDto(CSVRecord record, int rowNumber) {
        CsvRowDto row = CsvRowDto.builder()
                .rowNumber(rowNumber)
                .isValid(true)
                .build();

        // Map person fields
        row.setFirstName(getFieldValue(record, "first_name", "firstname", "first"));
        row.setLastName(getFieldValue(record, "last_name", "lastname", "last", "surname"));
        row.setTitle(getFieldValue(record, "title", "job_title", "position"));
        row.setFunctions(getFieldValue(record, "functions", "department", "function"));
        row.setSeniority(getFieldValue(record, "seniority", "level", "seniority_level"));
        row.setPrimaryEmail(getFieldValue(record, "email", "email_address", "work_email"));
        row.setPrimaryPhone(getFieldValue(record, "phone", "phone_number", "mobile"));
        row.setLinkedinUrl(getFieldValue(record, "linkedin", "linkedin_url", "linkedin_profile"));

        // Parse LinkedIn connections
        String connectionsStr = getFieldValue(record, "linkedin_connections", "connections");
        if (connectionsStr != null) {
            try {
                row.setLinkedinConnections(Integer.parseInt(connectionsStr.replaceAll("[^0-9]", "")));
            } catch (NumberFormatException e) {
                // Ignore invalid number formats
            }
        }

        // Map company fields
        row.setCompanyName(getFieldValue(record, "company", "company_name", "organization"));
        row.setCompanyDomain(getFieldValue(record, "domain", "company_domain"));
        row.setIndustry(getFieldValue(record, "industry", "sector"));
        row.setCompanyWebsite(getFieldValue(record, "website", "company_website", "url"));
        row.setCompanyLinkedin(getFieldValue(record, "company_linkedin", "company_linkedin_url"));

        // Parse employee count
        String employeeCountStr = getFieldValue(record, "employee_count", "employees", "company_size");
        if (employeeCountStr != null) {
            try {
                row.setEmployeeCount(Integer.parseInt(employeeCountStr.replaceAll("[^0-9]", "")));
            } catch (NumberFormatException e) {
                row.setEmployeeCountRange(employeeCountStr);
            }
        }

        // Map location fields
        row.setCity(getFieldValue(record, "city", "location_city"));
        row.setState(getFieldValue(record, "state", "province", "region"));
        row.setCountry(getFieldValue(record, "country", "nation"));
        row.setPostalCode(getFieldValue(record, "postal_code", "zip", "zipcode"));

        return row;
    }

    private String getFieldValue(CSVRecord record, String... fieldNames) {
        for (String fieldName : fieldNames) {
            try {
                if (record.isMapped(fieldName)) {
                    String value = record.get(fieldName);
                    if (value != null && !value.trim().isEmpty()) {
                        return value.trim();
                    }
                }
            } catch (IllegalArgumentException e) {
                // Field not found, try next
            }
        }
        return null;
    }

    private List<CsvRowDto> validateRows(List<CsvRowDto> rows, List<ImportErrorDto> errors, CsvImportRequest request) {
        List<CsvRowDto> validRows = new ArrayList<>();

        for (CsvRowDto row : rows) {
            boolean isValid = true;

            // Validate required fields
            // 1. Company name is always required
            if (row.getCompanyName() == null || row.getCompanyName().isEmpty()) {
                row.addValidationError("Company name is required");
                isValid = false;
            }

            // 2. Either email OR (first name + last name) must be provided
            boolean hasEmail = row.getPrimaryEmail() != null && !row.getPrimaryEmail().trim().isEmpty();
            boolean hasFirstName = row.getFirstName() != null && !row.getFirstName().trim().isEmpty();
            boolean hasLastName = row.getLastName() != null && !row.getLastName().trim().isEmpty();
            boolean hasFullName = hasFirstName && hasLastName;

            if (!hasEmail && !hasFullName) {
                if (!hasEmail) {
                    row.addValidationError("Either email or full name (first + last) is required - email missing");
                }
                if (!hasFullName) {
                    if (!hasFirstName) {
                        row.addValidationError("Either email or full name (first + last) is required - first name missing");
                    }
                    if (!hasLastName) {
                        row.addValidationError("Either email or full name (first + last) is required - last name missing");
                    }
                }
                isValid = false;
            }


            // Add validation errors to global error list
            if (row.getValidationErrors() != null) {
                for (String error : row.getValidationErrors()) {
                    errors.add(ImportErrorDto.builder()
                            .rowNumber(row.getRowNumber())
                            .errorType("VALIDATION")
                            .errorMessage(error)
                            .build());
                }
            }

            if (isValid) {
                validRows.add(row);
            }
        }

        log.info("Validated {} rows, {} valid, {} with errors", rows.size(), validRows.size(), errors.size());
        return validRows;
    }

    private ProcessResult processValidRows(List<CsvRowDto> validRows, CsvImportRequest request,
                                           String userEmail, String importId, ImportStatsDto stats) {
        List<Long> personIds = new ArrayList<>();
        int processedCount = 0;

        for (CsvRowDto row : validRows) {
            try {
                // Process company
                Company company = findOrCreateCompany(row, request, stats);

                // Process location
                Location location = findOrCreateLocation(row, request, stats);

                // Process person
                Person person = findOrCreatePerson(row, company, location, request, stats);

                personIds.add(person.getId());
                processedCount++;

                // Update progress every 100 records
                if (processedCount % 100 == 0) {
                    double progress = 20.0 + (60.0 * processedCount / validRows.size());
                    updateProgress(importId, "PROCESSING", (long) validRows.size(),
                            (long) processedCount, progress,
                            String.format("Processed %d/%d records...", processedCount, validRows.size()));
                }

            } catch (Exception e) {
                log.warn("Error processing row {}: {}", row.getRowNumber(), e.getMessage());
                // Continue processing other rows
            }
        }

        return new ProcessResult(personIds);
    }

    private Company findOrCreateCompany(CsvRowDto row, CsvImportRequest request, ImportStatsDto stats) {
        String companyName = row.getCompanyName();

        // Try to find existing company
        Optional<Company> existingCompany = companyRepository.findByNameIgnoreCase(companyName);

        if (existingCompany.isPresent()) {
            incrementExistingCompaniesLinked(stats); // Use safe increment
            return existingCompany.get();
        }

        // Create new company if allowed
        if (request.isCreateMissingCompanies()) {
            Company company = Company.builder()
                    .name(companyName)
                    .domain(row.getCompanyDomain())
                    .industry(row.getIndustry())
                    .employeeCount(row.getEmployeeCount())
                    .employeeCountRange(row.getEmployeeCountRange())
                    .website(row.getCompanyWebsite())
                    .linkedinUrl(row.getCompanyLinkedin())
                    .vatNumber(row.getVatNumber())
                    .revenue(row.getRevenue())
                    .lastBalanceSheetDate(row.getLastBalanceSheetDate())
                    .annualRevenue(row.getAnnualRevenue())
                    .totalFunding(row.getTotalFunding())
                    .latestFunding(row.getLatestFunding())
                    .latestFundingAmount(row.getLatestFundingAmount())
                    .lastRaisedAt(row.getLastRaisedAt())
                    .companyAddress(row.getCompanyAddress())
                    .companyEmail(row.getCompanyEmail())
                    .companyPhone(row.getCompanyPhone())
                    .facebookUrl(row.getFacebookUrl())
                    .twitterUrl(row.getTwitterUrl())
                    .seoDescription(row.getSeoDescription())
                    .technologies(row.getTechnologies())
                    .build();

            company = companyRepository.save(company);
            incrementNewCompaniesCreated(stats); // Use safe increment
            return company;
        }

        throw new RuntimeException("Company not found and creation disabled: " + companyName);
    }

    private Location findOrCreateLocation(CsvRowDto row, CsvImportRequest request, ImportStatsDto stats) {
        String city = row.getCity();
        String state = row.getState();
        String country = row.getCountry();

        if (country == null || country.isEmpty()) {
            country = "Unknown"; // Default country
        }

        // Try to find existing location
        Optional<Location> existingLocation = locationRepository.findByExactLocation(city, state, country);

        if (existingLocation.isPresent()) {
            stats.setExistingLocationsLinked(stats.getExistingLocationsLinked() + 1);
            return existingLocation.get();
        }

        // Create new location if allowed
        if (request.isCreateMissingLocations()) {
            Location location = Location.builder()
                    .city(city)
                    .state(state)
                    .country(country)
                    .postalCode(row.getPostalCode())
                    .build();

            location = locationRepository.save(location);
            stats.setNewLocationsCreated(stats.getNewLocationsCreated() + 1);
            return location;
        }

        throw new RuntimeException("Location not found and creation disabled");
    }

    private Person findOrCreatePerson(CsvRowDto row, Company company, Location location,
                                      CsvImportRequest request, ImportStatsDto stats) {
        String email = row.getPrimaryEmail();

        // Check for existing person by email
        if (email != null && !email.isEmpty()) {
            Optional<Person> existingPerson = personRepository.findByEmail(email);

            if (existingPerson.isPresent()) {
                Person person = existingPerson.get();

                if ("UPDATE".equals(request.getDuplicateStrategy())) {
                    // Update existing person
                    updatePersonFromRow(person, row, company, location);
                    person = personRepository.save(person);
                    stats.setExistingPeopleUpdated(stats.getExistingPeopleUpdated() + 1);
                    return person;
                } else if ("SKIP".equals(request.getDuplicateStrategy()) || request.isSkipDuplicates()) {
                    // Skip duplicate
                    stats.setDuplicatesFound(stats.getDuplicatesFound() + 1);
                    return person;
                }
                // For CREATE_NEW, continue to create new person
            }
        }

        // Create new person
        Person person = Person.builder()
                .firstName(row.getFirstName())
                .lastName(row.getLastName())
                .title(row.getTitle())
                .functions(row.getFunctions())
                .seniority(parseSeniority(row.getSeniority()))
                .company(company)
                .location(location)
                .primaryEmail(email)
                .emailConfidence(email != null ? BigDecimal.valueOf(0.8) : null)
                .primaryPhone(row.getPrimaryPhone())
                .linkedinUrl(row.getLinkedinUrl())
                .linkedinConnections(row.getLinkedinConnections())
                .departments(row.getDepartments())
                .emailStatus(row.getEmailStatus())
                .mobilePhone(row.getMobilePhone())
                .corporatePhone(row.getCorporatePhone())
                .isEnriched(false)
                .dataQualityScore(calculateDataQualityScore(row))
                .build();

        person = personRepository.save(person);
        stats.setNewPeopleCreated(stats.getNewPeopleCreated() + 1);

        return person;
    }

    private void updatePersonFromRow(Person person, CsvRowDto row, Company company, Location location) {
        // Update fields only if new values are provided
        if (row.getFirstName() != null) person.setFirstName(row.getFirstName());
        if (row.getLastName() != null) person.setLastName(row.getLastName());
        if (row.getTitle() != null) person.setTitle(row.getTitle());
        if (row.getFunctions() != null) person.setFunctions(row.getFunctions());
        if (row.getSeniority() != null) person.setSeniority(parseSeniority(row.getSeniority()));
        if (company != null) person.setCompany(company);
        if (location != null) person.setLocation(location);
        if (row.getPrimaryPhone() != null) person.setPrimaryPhone(row.getPrimaryPhone());
        if (row.getLinkedinUrl() != null) person.setLinkedinUrl(row.getLinkedinUrl());
        if (row.getLinkedinConnections() != null) person.setLinkedinConnections(row.getLinkedinConnections());
        if (row.getDepartments() != null) person.setDepartments(row.getDepartments());
        if (row.getEmailStatus() != null) person.setEmailStatus(row.getEmailStatus());
        if (row.getMobilePhone() != null) person.setMobilePhone(row.getMobilePhone());
        if (row.getCorporatePhone() != null) person.setCorporatePhone(row.getCorporatePhone());

        // Recalculate data quality score
        person.setDataQualityScore(calculateDataQualityScore(row));
    }

    private Person.SeniorityLevel parseSeniority(String seniority) {
        if (seniority == null || seniority.isEmpty()) {
            return null;
        }

        String lower = seniority.toLowerCase();
        if (lower.contains("entry") || lower.contains("junior")) {
            return Person.SeniorityLevel.ENTRY;
        } else if (lower.contains("mid") || lower.contains("intermediate")) {
            return Person.SeniorityLevel.MID;
        } else if (lower.contains("senior") || lower.contains("lead")) {
            return Person.SeniorityLevel.SENIOR;
        } else if (lower.contains("executive") || lower.contains("director") ||
                lower.contains("vp") || lower.contains("ceo") || lower.contains("cto")) {
            return Person.SeniorityLevel.EXECUTIVE;
        }

        return Person.SeniorityLevel.MID; // Default
    }

    private BigDecimal calculateDataQualityScore(CsvRowDto row) {
        double score = 0.0;
        int totalFields = 0;
        int filledFields = 0;

        // Required fields (weight: 0.4)
        totalFields += 3;
        if (row.getFirstName() != null && !row.getFirstName().isEmpty()) filledFields++;
        if (row.getLastName() != null && !row.getLastName().isEmpty()) filledFields++;
        if (row.getCompanyName() != null && !row.getCompanyName().isEmpty()) filledFields++;

        // Important optional fields (weight: 0.6)
        totalFields += 5;
        if (row.getPrimaryEmail() != null && !row.getPrimaryEmail().isEmpty()) filledFields++;
        if (row.getTitle() != null && !row.getTitle().isEmpty()) filledFields++;
        if (row.getPrimaryPhone() != null && !row.getPrimaryPhone().isEmpty()) filledFields++;
        if (row.getCity() != null && !row.getCity().isEmpty()) filledFields++;
        if (row.getCountry() != null && !row.getCountry().isEmpty()) filledFields++;

        // Calculate base score
        score = (double) filledFields / totalFields;

        // Bonus for having email
        if (row.getPrimaryEmail() != null && !row.getPrimaryEmail().trim().isEmpty()) {
            score += 0.1;
        }

        // Bonus for LinkedIn profile
        if (row.getLinkedinUrl() != null && !row.getLinkedinUrl().isEmpty()) {
            score += 0.05;
        }

        // Cap at 1.0
        score = Math.min(score, 1.0);

        return BigDecimal.valueOf(score).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    private void createListWithPeople(List<Long> personIds, CsvImportRequest request, String userEmail) {
        if (personIds.isEmpty()) {
            log.warn("No people to add to list - skipping list creation");
            return;
        }

        try {
            // Create the list
            ListRequest listRequest = ListRequest.builder()
                    .name(request.getListName())
                    .description(request.getDescription())
                    .isShared(false)
                    .build();

            ListDto createdList = listService.createList(listRequest, userEmail);

            // Add people to the list in batches
            int batchSize = 100;
            for (int i = 0; i < personIds.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, personIds.size());
                List<Long> batch = personIds.subList(i, endIndex);

                AddToListRequest addRequest = AddToListRequest.builder()
                        .personIds(batch)
                        .build();

                listService.addItemsToList(createdList.getId(), addRequest, userEmail);
            }

            log.info("Created list '{}' with {} people", request.getListName(), personIds.size());

        } catch (Exception e) {
            log.error("Failed to create list with imported people: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create list: " + e.getMessage());
        }
    }

    private void updateProgress(String importId, String phase, Long totalRows, Long processedRows,
                                Double progressPercentage, String currentOperation) {
        ImportProgressDto progress = ImportProgressDto.builder()
                .importId(importId)
                .currentPhase(phase)
                .totalRows(totalRows)
                .processedRows(processedRows)
                .progressPercentage(progressPercentage)
                .lastUpdated(LocalDateTime.now())
                .currentOperation(currentOperation)
                .build();

        progressCache.put(importId, progress);
        log.debug("Updated progress for import {}: {}% - {}", importId, progressPercentage, currentOperation);
    }

    private String buildImportSettings(CsvImportRequest request) {
        // Convert import settings to JSON string for storage
        Map<String, Object> settings = new HashMap<>();
        settings.put("skipDuplicates", request.isSkipDuplicates());
        settings.put("createMissingCompanies", request.isCreateMissingCompanies());
        settings.put("createMissingLocations", request.isCreateMissingLocations());
        settings.put("validateEmails", request.isValidateEmails());
        settings.put("enrichOnImport", request.isEnrichOnImport());
        settings.put("duplicateStrategy", request.getDuplicateStrategy());

        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(settings);
        } catch (Exception e) {
            log.warn("Failed to serialize import settings: {}", e.getMessage());
            return "{}";
        }
    }

    private String serializeErrors(List<ImportErrorDto> errors) {
        try {
            return objectMapper.writeValueAsString(errors);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize import errors: {}", e.getMessage());
            return "[]";
        }
    }

    private List<ImportErrorDto> deserializeErrors(String errorsJson) {
        if (errorsJson == null || errorsJson.trim().isEmpty()) {
            log.debug("errorsJson is null or empty");
            return new ArrayList<>();
        }
        try {
            log.debug("Deserializing errors JSON: {}", errorsJson);
            List<ImportErrorDto> errors = objectMapper.readValue(errorsJson, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, ImportErrorDto.class));
            log.debug("Successfully deserialized {} errors", errors.size());
            return errors;
        } catch (JsonProcessingException e) {
            log.warn("Failed to deserialize import errors: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    private CsvImportResponse mapToImportResponse(ImportJob importJob) {
        return CsvImportResponse.builder()
                .importId(importJob.getImportId())
                .fileName(importJob.getFileName())
                .status(importJob.getStatus().name())
                .totalRows(importJob.getTotalRows())
                .processedRows(importJob.getProcessedRows())
                .successfulRows(importJob.getSuccessfulRows())
                .skippedRows(importJob.getSkippedRows())
                .errorRows(importJob.getErrorRows())
                .progressPercentage(importJob.getProgressPercentage())
                .startedAt(importJob.getStartedAt())
                .completedAt(importJob.getCompletedAt())
                .listName(importJob.getListName())
                .errors(deserializeErrors(importJob.getErrorsJson()))
                .build();
    }

    // Helper class for processing results
    private static class ProcessResult {
        private final List<Long> personIds;

        public ProcessResult(List<Long> personIds) {
            this.personIds = personIds;
        }

        public List<Long> getPersonIds() {
            return personIds;
        }
    }

    // Cleanup method to be called by scheduled job
    @Transactional
    public void cleanupOldImports() {
        LocalDateTime cutoffDate = LocalDateTime.now()
                .minusDays(applicationProperties.getImportConfig().getCleanupOldJobsDays());

        try {
            importJobRepository.deleteOldImportJobs(cutoffDate);
            log.info("Cleaned up old import jobs before: {}", cutoffDate);
        } catch (Exception e) {
            log.error("Failed to cleanup old import jobs: {}", e.getMessage());
        }

        // Clean up progress cache for completed imports older than 1 hour
        LocalDateTime cacheCleanupTime = LocalDateTime.now().minusHours(1);
        progressCache.entrySet().removeIf(entry ->
                entry.getValue().getLastUpdated().isBefore(cacheCleanupTime) &&
                        ("COMPLETED".equals(entry.getValue().getCurrentPhase()) ||
                                "FAILED".equals(entry.getValue().getCurrentPhase()))
        );
    }

    // Method to handle stuck/stale imports
    @Transactional
    public void handleStaleImports() {
        LocalDateTime staleTime = LocalDateTime.now().minusHours(2); // 2 hours timeout
        List<ImportJob> staleImports = importJobRepository.findStaleImports(staleTime);

        for (ImportJob staleImport : staleImports) {
            log.warn("Found stale import job: {} - marking as failed", staleImport.getImportId());

            staleImport.setStatus(ImportJob.ImportStatus.FAILED);
            staleImport.setErrorMessage("Import timed out - process may have been interrupted");
            staleImport.setCompletedAt(LocalDateTime.now());
            importJobRepository.save(staleImport);

            // Remove from progress cache
            progressCache.remove(staleImport.getImportId());
        }
    }

    // Additional validation method for file content
    private void validateFileContent(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("CSV file is empty");
        }

        if (file.getSize() > applicationProperties.getImportConfig().getMaxFileSize()) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of " +
                    applicationProperties.getImportConfig().getMaxFileSize() + " bytes");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("Only CSV files are supported");
        }
    }

    // Method to estimate processing time
    private String estimateProcessingTime(int totalRows) {
        // Rough estimation: 100 rows per second
        int estimatedSeconds = totalRows / 100;

        if (estimatedSeconds < 60) {
            return estimatedSeconds + " seconds";
        } else if (estimatedSeconds < 3600) {
            return (estimatedSeconds / 60) + " minutes";
        } else {
            return (estimatedSeconds / 3600) + " hours";
        }
    }

    // Method to get import statistics for admin dashboard
    @Transactional(readOnly = true)
    public ImportStatsOverviewDto getImportStatsOverview() {
        Long totalImports = importJobRepository.getTotalImportCount();
        Long successfulImports = importJobRepository.getSuccessfulImportCount();
        Long failedImports = importJobRepository.getFailedImportCount();
        Long totalRecordsImported = importJobRepository.getTotalRecordsImported();

        // Get largest import
        var largestImports = importJobRepository.findLargestImports(
                org.springframework.data.domain.PageRequest.of(0, 1)
        );
        Long largestImport = largestImports.hasContent() ?
                largestImports.getContent().get(0).getSuccessfulRows() : 0L;

        // Get most active user
        var activeUsers = importJobRepository.findMostActiveUsers(
                org.springframework.data.domain.PageRequest.of(0, 1)
        );
        String mostActiveUser = "N/A";
        if (activeUsers.hasContent()) {
            Object[] userData = activeUsers.getContent().get(0);
            User user = (User) userData[0];
            mostActiveUser = user.getEmail();
        }

        return ImportStatsOverviewDto.builder()
                .totalImports(totalImports)
                .successfulImports(successfulImports)
                .failedImports(failedImports)
                .totalRecordsImported(totalRecordsImported)
                .averageImportTime("2.5 minutes") // This would need real calculation
                .largestImport(largestImport)
                .mostActiveUser(mostActiveUser)
                .build();
    }

    private void incrementNewCompaniesCreated(ImportStatsDto stats) {
        if (stats.getNewCompaniesCreated() == null) {
            stats.setNewCompaniesCreated(1L);
        } else {
            stats.setNewCompaniesCreated(stats.getNewCompaniesCreated() + 1);
        }
    }

    private void incrementExistingCompaniesLinked(ImportStatsDto stats) {
        if (stats.getExistingCompaniesLinked() == null) {
            stats.setExistingCompaniesLinked(1L);
        } else {
            stats.setExistingCompaniesLinked(stats.getExistingCompaniesLinked() + 1);
        }
    }

    private void incrementNewLocationsCreated(ImportStatsDto stats) {
        if (stats.getNewLocationsCreated() == null) {
            stats.setNewLocationsCreated(1L);
        } else {
            stats.setNewLocationsCreated(stats.getNewLocationsCreated() + 1);
        }
    }

    private void incrementExistingLocationsLinked(ImportStatsDto stats) {
        if (stats.getExistingLocationsLinked() == null) {
            stats.setExistingLocationsLinked(1L);
        } else {
            stats.setExistingLocationsLinked(stats.getExistingLocationsLinked() + 1);
        }
    }

    private void incrementNewPeopleCreated(ImportStatsDto stats) {
        if (stats.getNewPeopleCreated() == null) {
            stats.setNewPeopleCreated(1L);
        } else {
            stats.setNewPeopleCreated(stats.getNewPeopleCreated() + 1);
        }
    }

    private void incrementExistingPeopleUpdated(ImportStatsDto stats) {
        if (stats.getExistingPeopleUpdated() == null) {
            stats.setExistingPeopleUpdated(1L);
        } else {
            stats.setExistingPeopleUpdated(stats.getExistingPeopleUpdated() + 1);
        }
    }

    private void incrementDuplicatesFound(ImportStatsDto stats) {
        if (stats.getDuplicatesFound() == null) {
            stats.setDuplicatesFound(1L);
        } else {
            stats.setDuplicatesFound(stats.getDuplicatesFound() + 1);
        }
    }
}
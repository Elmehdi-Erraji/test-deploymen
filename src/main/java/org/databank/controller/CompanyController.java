package org.databank.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.databank.dto.*;
import org.databank.service.CompanyService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyDto>>> searchCompanies(
            @Valid @ModelAttribute CompanySearchRequest searchRequest) {

        PagedResponse<CompanyDto> companies = companyService.searchCompanies(searchRequest);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyDto>> getCompanyById(@PathVariable Long id) {
        CompanyDto company = companyService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(company));
    }

    @GetMapping("/industry/{industry}")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyDto>>> getCompaniesByIndustry(
            @PathVariable String industry,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<CompanyDto> companies = companyService.findByIndustry(industry, page, size);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    @GetMapping("/employee-range")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyDto>>> getCompaniesByEmployeeRange(
            @RequestParam(required = false) Integer minEmployees,
            @RequestParam(required = false) Integer maxEmployees,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<CompanyDto> companies = companyService.findByEmployeeCountRange(minEmployees, maxEmployees, page, size);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    @GetMapping("/with-linkedin")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyDto>>> getCompaniesWithLinkedin(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<CompanyDto> companies = companyService.findCompaniesWithLinkedin(page, size);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    @GetMapping("/with-website")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyDto>>> getCompaniesWithWebsite(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<CompanyDto> companies = companyService.findCompaniesWithWebsite(page, size);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    @GetMapping("/largest")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyDto>>> getLargestCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<CompanyDto> companies = companyService.findLargestCompanies(page, size);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    @GetMapping("/top-industries")
    public ResponseEntity<ApiResponse<List<IndustryStatsDto>>> getTopIndustries(
            @RequestParam(defaultValue = "10") int limit) {

        List<IndustryStatsDto> industries = companyService.getTopIndustries(limit);
        return ResponseEntity.ok(ApiResponse.success(industries));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getCompanyStats() {
        DashboardStatsDto stats = companyService.getCompanyStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ApiResponse<CompanyDto>> getCompanyByName(@PathVariable String name) {
        CompanyDto company = companyService.findByName(name);
        return ResponseEntity.ok(ApiResponse.success(company));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<CompanyDto>>> getCompaniesByIds(@RequestBody List<Long> ids) {
        List<CompanyDto> companies = companyService.findByIds(ids);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }
}
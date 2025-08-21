package org.databank.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.databank.dto.*;
import org.databank.entity.Person;
import org.databank.service.PersonService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/people")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class PersonController {

    private final PersonService personService;

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<PersonDto>>> searchPeople(
            @Valid @ModelAttribute SearchRequest searchRequest,
            Authentication authentication) {

        String userRole = authentication.getAuthorities().iterator().next().getAuthority();
        PagedResponse<PersonDto> people = personService.searchPeople(searchRequest, userRole);
        return ResponseEntity.ok(ApiResponse.success(people));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PersonDto>> getPersonById(@PathVariable Long id) {
        PersonDto person = personService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(person));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<PagedResponse<PersonDto>>> getPeopleByCompany(
            @PathVariable Long companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<PersonDto> people = personService.findByCompanyId(companyId, page, size);
        return ResponseEntity.ok(ApiResponse.success(people));
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<ApiResponse<PagedResponse<PersonDto>>> getPeopleByLocation(
            @PathVariable Long locationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<PersonDto> people = personService.findByLocationId(locationId, page, size);
        return ResponseEntity.ok(ApiResponse.success(people));
    }

    @GetMapping("/seniority/{seniority}")
    public ResponseEntity<ApiResponse<PagedResponse<PersonDto>>> getPeopleBySeniority(
            @PathVariable Person.SeniorityLevel seniority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<PersonDto> people = personService.findBySeniority(seniority, page, size);
        return ResponseEntity.ok(ApiResponse.success(people));
    }

    @GetMapping("/with-emails")
    public ResponseEntity<ApiResponse<PagedResponse<PersonDto>>> getPeopleWithEmails(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<PersonDto> people = personService.findPeopleWithEmails(page, size);
        return ResponseEntity.ok(ApiResponse.success(people));
    }

    @GetMapping("/enriched")
    public ResponseEntity<ApiResponse<PagedResponse<PersonDto>>> getEnrichedPeople(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<PersonDto> people = personService.findEnrichedPeople(page, size);
        return ResponseEntity.ok(ApiResponse.success(people));
    }

    @GetMapping("/high-quality")
    public ResponseEntity<ApiResponse<PagedResponse<PersonDto>>> getHighQualityPeople(
            @RequestParam(defaultValue = "0.8") Double minScore,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<PersonDto> people = personService.findHighQualityPeople(minScore, page, size);
        return ResponseEntity.ok(ApiResponse.success(people));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<PersonDto>>> getPeopleByIds(@RequestBody List<Long> ids) {
        List<PersonDto> people = personService.findByIds(ids);
        return ResponseEntity.ok(ApiResponse.success(people));
    }

    @GetMapping("/can-export")
    public ResponseEntity<ApiResponse<Boolean>> canExport(
            @RequestParam int recordCount,
            Authentication authentication) {

        boolean canExport = personService.canExport(authentication.getName(), recordCount);
        return ResponseEntity.ok(ApiResponse.success(canExport));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getPersonStats() {
        DashboardStatsDto stats = personService.getPersonStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/company/{companyId}/count")
    public ResponseEntity<ApiResponse<Long>> getPersonCountByCompany(@PathVariable Long companyId) {
        Long count = personService.countByCompanyId(companyId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    // Keyword-based endpoints

    @GetMapping("/keywords/{keyword}")
    public ResponseEntity<ApiResponse<PagedResponse<PersonDto>>> getPeopleByKeyword(
            @PathVariable String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<PersonDto> people = personService.findByKeyword(keyword, page, size);
        return ResponseEntity.ok(ApiResponse.success(people));
    }

    @GetMapping("/management-level/{level}")
    public ResponseEntity<ApiResponse<PagedResponse<PersonDto>>> getPeopleByManagementLevel(
            @PathVariable String level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResponse<PersonDto> people = personService.findByManagementLevel(level, page, size);
        return ResponseEntity.ok(ApiResponse.success(people));
    }
}
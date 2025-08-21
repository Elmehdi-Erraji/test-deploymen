package org.databank.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.databank.entity.Person;
import org.databank.repository.PersonRepository;
import org.databank.service.KeywordService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeywordMigrationService {
    
    private final PersonRepository personRepository;
    private final KeywordService keywordService;
    private static final int BATCH_SIZE = 100;
    
    @Transactional
    public void migrateExistingPersonData() {
        log.info("Starting keyword migration for existing person data");
        
        long totalCount = personRepository.count();
        log.info("Total people to migrate: {}", totalCount);
        
        int pageNumber = 0;
        long migratedCount = 0;
        
        while (true) {
            Pageable pageable = PageRequest.of(pageNumber, BATCH_SIZE);
            Page<Person> peoplePage = personRepository.findAll(pageable);
            
            if (peoplePage.isEmpty()) {
                break;
            }
            
            List<Person> people = peoplePage.getContent();
            
            for (Person person : people) {
                if (person.getKeywords() == null || person.getKeywords().length == 0) {
                    String[] keywords = extractPersonKeywords(person);
                    person.setKeywords(keywords);
                    migratedCount++;
                }
            }
            
            // Save batch
            personRepository.saveAll(people);
            
            log.info("Migrated batch {}: {} people processed, {} total migrated so far", 
                    pageNumber + 1, people.size(), migratedCount);
            
            pageNumber++;
        }
        
        log.info("Keyword migration completed. Total people migrated: {}", migratedCount);
    }
    
    private String[] extractPersonKeywords(Person person) {
        Set<String> keywords = new HashSet<>();
        
        // Extract from title
        if (person.getTitle() != null) {
            String[] titleKeywords = keywordService.extractKeywords(person.getTitle(), "title");
            for (String keyword : titleKeywords) {
                keywords.add(keyword.toLowerCase());
            }
        }
        
        // Extract from functions
        if (person.getFunctions() != null) {
            String[] functionKeywords = keywordService.extractKeywords(person.getFunctions(), "functions");
            for (String keyword : functionKeywords) {
                keywords.add(keyword.toLowerCase());
            }
        }
        
        // Add seniority as keyword
        if (person.getSeniority() != null) {
            String seniorityKeyword = mapSeniorityToKeyword(person.getSeniority());
            if (seniorityKeyword != null) {
                keywords.add(seniorityKeyword);
            }
        }
        
        // Add some basic job function keywords based on title patterns
        if (person.getTitle() != null) {
            keywords.addAll(extractJobFunctionKeywords(person.getTitle().toLowerCase()));
        }
        
        return keywords.toArray(new String[0]);
    }
    
    private String mapSeniorityToKeyword(Person.SeniorityLevel seniority) {
        switch (seniority) {
            case ENTRY -> {
                return "entry";
            }
            case MID -> {
                return "mid";
            }
            case SENIOR -> {
                return "senior";
            }
            case EXECUTIVE -> {
                return "executive";
            }
            default -> {
                return null;
            }
        }
    }
    
    private Set<String> extractJobFunctionKeywords(String title) {
        Set<String> keywords = new HashSet<>();
        
        // Engineering & Technical
        if (title.contains("engineer") || title.contains("developer") || title.contains("programmer")) {
            keywords.add("software-development");
        }
        
        // Sales
        if (title.contains("sales") || title.contains("account manager") || title.contains("business development")) {
            keywords.add("sales-role");
        }
        
        // Marketing
        if (title.contains("marketing") || title.contains("brand") || title.contains("content")) {
            keywords.add("marketing-role");
        }
        
        // Finance
        if (title.contains("finance") || title.contains("accounting") || title.contains("financial")) {
            keywords.add("finance-role");
        }
        
        // Human Resources
        if (title.contains("hr") || title.contains("human resources") || title.contains("recruiting")) {
            keywords.add("human-resources-role");
        }
        
        // Product
        if (title.contains("product")) {
            keywords.add("product-management");
        }
        
        // Operations
        if (title.contains("operations") || title.contains("logistics") || title.contains("supply chain")) {
            keywords.add("operations");
        }
        
        // Legal
        if (title.contains("legal") || title.contains("counsel") || title.contains("attorney")) {
            keywords.add("legal");
        }
        
        // Design
        if (title.contains("design") || title.contains("ux") || title.contains("ui")) {
            keywords.add("art-design");
        }
        
        // IT
        if (title.contains("information technology") || title.contains(" it ") || 
            title.contains("system") || title.contains("infrastructure")) {
            keywords.add("information-technology");
        }
        
        return keywords;
    }
    
    /**
     * Utility method to update keywords for a specific person
     */
    @Transactional
    public void updatePersonKeywords(Long personId) {
        log.info("Updating keywords for person ID: {}", personId);
        
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new RuntimeException("Person not found: " + personId));
        
        String[] keywords = extractPersonKeywords(person);
        person.setKeywords(keywords);
        
        personRepository.save(person);
        
        log.info("Updated keywords for person {}: {}", personId, String.join(", ", keywords));
    }
    
    /**
     * Count people without keywords
     */
    @Transactional(readOnly = true)
    public long countPeopleWithoutKeywords() {
        return personRepository.count() - personRepository.findAll().stream()
                .mapToLong(p -> (p.getKeywords() != null && p.getKeywords().length > 0) ? 1 : 0)
                .sum();
    }
}
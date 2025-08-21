package org.databank.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.databank.entity.Keyword;
import org.databank.entity.KeywordCategory;
import org.databank.repository.KeywordCategoryRepository;
import org.databank.repository.KeywordRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeywordDataMigrationService implements ApplicationRunner {
    
    private final KeywordCategoryRepository categoryRepository;
    private final KeywordRepository keywordRepository;
    private final ObjectMapper objectMapper;
    
    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Only run migration if database is empty
        if (categoryRepository.count() == 0 && keywordRepository.count() == 0) {
            log.info("Starting keyword data migration from keywords-map.json");
            migrateKeywordData();
            log.info("Keyword data migration completed");
        } else {
            log.info("Keyword data already exists, skipping migration");
        }
    }
    
    @Transactional
    public void migrateKeywordData() throws IOException {
        ClassPathResource resource = new ClassPathResource("keywords-map.json");
        
        try (InputStream inputStream = resource.getInputStream()) {
            JsonNode rootNode = objectMapper.readTree(inputStream);
            JsonNode keywordCategories = rootNode.path("keywordCategories");
            
            // Create Management Level category
            createManagementLevelCategory(keywordCategories.path("managementLevel"));
            
            // Create Department & Job Function categories
            createDepartmentJobFunctionCategories(keywordCategories.path("departmentJobFunction"));
            
        } catch (IOException e) {
            log.error("Error reading keywords-map.json", e);
            throw e;
        }
    }
    
    private void createManagementLevelCategory(JsonNode managementLevelNode) {
        KeywordCategory category = KeywordCategory.builder()
                .name(managementLevelNode.path("name").asText())
                .slug(managementLevelNode.path("slug").asText())
                .type(KeywordCategory.FilterType.SINGLE_SELECT)
                .sortOrder(1)
                .isActive(true)
                .build();
        
        category = categoryRepository.save(category);
        log.info("Created category: {}", category.getName());
        
        // Create keywords for management level
        JsonNode keywordsNode = managementLevelNode.path("keywords");
        List<Keyword> keywords = new ArrayList<>();
        
        for (JsonNode keywordNode : keywordsNode) {
            Keyword keyword = createKeywordFromNode(keywordNode, category);
            keywords.add(keyword);
        }
        
        keywordRepository.saveAll(keywords);
        log.info("Created {} management level keywords", keywords.size());
    }
    
    private void createDepartmentJobFunctionCategories(JsonNode departmentJobFunctionNode) {
        // Create parent category
        KeywordCategory parentCategory = KeywordCategory.builder()
                .name(departmentJobFunctionNode.path("name").asText())
                .slug(departmentJobFunctionNode.path("slug").asText())
                .type(KeywordCategory.FilterType.MULTI_SELECT)
                .sortOrder(2)
                .isActive(true)
                .build();
        
        parentCategory = categoryRepository.save(parentCategory);
        log.info("Created parent category: {}", parentCategory.getName());
        
        // Create child categories
        JsonNode categoriesNode = departmentJobFunctionNode.path("categories");
        int sortOrder = 1;
        
        for (JsonNode categoryNode : categoriesNode) {
            KeywordCategory childCategory = KeywordCategory.builder()
                    .name(categoryNode.path("name").asText())
                    .slug(categoryNode.path("slug").asText())
                    .parent(parentCategory)
                    .type(KeywordCategory.FilterType.MULTI_SELECT)
                    .sortOrder(sortOrder++)
                    .isActive(true)
                    .build();
            
            childCategory = categoryRepository.save(childCategory);
            log.info("Created child category: {}", childCategory.getName());
            
            // Create keywords for this category
            JsonNode keywordsNode = categoryNode.path("keywords");
            List<Keyword> keywords = new ArrayList<>();
            
            for (JsonNode keywordNode : keywordsNode) {
                Keyword keyword = createKeywordFromNode(keywordNode, childCategory);
                keywords.add(keyword);
            }
            
            keywordRepository.saveAll(keywords);
            log.info("Created {} keywords for category: {}", keywords.size(), childCategory.getName());
        }
    }
    
    private Keyword createKeywordFromNode(JsonNode keywordNode, KeywordCategory category) {
        List<String> aliasesList = new ArrayList<>();
        JsonNode aliasesNode = keywordNode.path("aliases");
        if (aliasesNode.isArray()) {
            for (JsonNode aliasNode : aliasesNode) {
                aliasesList.add(aliasNode.asText());
            }
        }
        
        // Convert List to String array
        String[] aliases = aliasesList.toArray(new String[0]);
        
        // Generate unique slug by combining original slug with category slug to avoid duplicates
        String baseSlug = keywordNode.path("slug").asText();
        String uniqueSlug = category.getSlug() + "-" + baseSlug;
        
        return Keyword.builder()
                .name(keywordNode.path("name").asText())
                .slug(uniqueSlug)
                .category(category)
                .aliases(aliases)
                .usageCount(keywordNode.path("count").asInt(0))
                .isTrending(false)
                .isFeatured(false)
                .build();
    }
}
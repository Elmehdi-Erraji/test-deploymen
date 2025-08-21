# Backend Implementation Tasks for Keywords Feature

## 🎯 Overview
Implement a comprehensive keyword filtering system that allows users to filter people and companies by management level and department/job function keywords.

## 📋 Task Breakdown

### 🗄️ **Task 1: Database Schema Updates**

#### 1.1 Add Keywords Column to People Table
```sql
-- Add keywords array column to people table
ALTER TABLE people ADD COLUMN keywords TEXT[];

-- Add GIN index for fast array operations
CREATE INDEX idx_people_keywords ON people USING gin(keywords);

-- Add composite index for common search patterns
CREATE INDEX idx_people_title_keywords ON people(title, keywords);
```

#### 1.2 Add Keywords Column to Companies Table (if not exists)
```sql
-- Check if companies already has keywords column, if not add it
ALTER TABLE companies ADD COLUMN IF NOT EXISTS keywords TEXT[];

-- Add GIN index for companies keywords
CREATE INDEX idx_companies_keywords ON companies USING gin(keywords);
```

#### 1.3 Create Keyword Management Tables
```sql
-- Keyword categories table
CREATE TABLE keyword_categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) UNIQUE NOT NULL,
    parent_id INTEGER REFERENCES keyword_categories(id),
    icon VARCHAR(50),
    type VARCHAR(20) DEFAULT 'multi-select', -- 'single-select' or 'multi-select'
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Keywords table
CREATE TABLE keywords (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) UNIQUE NOT NULL,
    category_id INTEGER REFERENCES keyword_categories(id),
    aliases TEXT[], -- Alternative names for matching
    usage_count INTEGER DEFAULT 0,
    is_trending BOOLEAN DEFAULT FALSE,
    is_featured BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for performance
CREATE INDEX idx_keywords_category ON keywords(category_id);
CREATE INDEX idx_keywords_slug ON keywords(slug);
CREATE INDEX idx_keyword_categories_parent ON keyword_categories(parent_id);
```

#### 1.4 Populate Seed Data
```sql
-- Insert main categories
INSERT INTO keyword_categories (name, slug, icon, type, sort_order) VALUES
('Management Level', 'management-level', '👔', 'single-select', 1),
('Department & Job Function', 'department-job-function', '🏢', 'multi-select', 2);

-- Insert subcategories for Department & Job Function
INSERT INTO keyword_categories (name, slug, parent_id, icon, sort_order) VALUES
('C-Suite', 'c-suite', 2, '🏆', 1),
('Information Technology', 'information-technology', 2, '💻', 2),
('Product', 'product', 2, '📦', 3),
-- ... (continue with all categories from JSON)
```

---

### 🏗️ **Task 2: Entity Updates**

#### 2.1 Update Person Entity
```java
// Add to Person.java
@Column(name = "keywords", columnDefinition = "TEXT[]")
private String[] keywords;

// Add helper methods
public boolean hasKeyword(String keyword) {
    return keywords != null && Arrays.asList(keywords).contains(keyword.toLowerCase());
}

public boolean hasAnyKeyword(List<String> keywordList) {
    if (keywords == null || keywordList == null) return false;
    return keywordList.stream().anyMatch(this::hasKeyword);
}

public boolean hasAllKeywords(List<String> keywordList) {
    if (keywords == null || keywordList == null) return false;
    return keywordList.stream().allMatch(this::hasKeyword);
}
```

#### 2.2 Create Keyword Entities
```java
@Entity
@Table(name = "keyword_categories")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String slug;
    private String icon;
    
    @Enumerated(EnumType.STRING)
    private FilterType type; // SINGLE_SELECT, MULTI_SELECT
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private KeywordCategory parent;
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<KeywordCategory> children = new ArrayList<>();
    
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    private List<Keyword> keywords = new ArrayList<>();
    
    private Integer sortOrder;
    private Boolean isActive;
    
    public enum FilterType {
        SINGLE_SELECT, MULTI_SELECT
    }
}

@Entity
@Table(name = "keywords")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Keyword {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String slug;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private KeywordCategory category;
    
    @Column(name = "aliases", columnDefinition = "TEXT[]")
    private String[] aliases;
    
    private Integer usageCount;
    private Boolean isTrending;
    private Boolean isFeatured;
}
```

---

### 📊 **Task 3: DTO Updates**

#### 3.1 Update Search Request DTOs
```java
// Add to SearchRequest.java
private List<String> keywords;              // Exact keyword matches
private List<String> managementLevels;      // Management level filter
private List<String> departments;           // Department filter
private List<String> jobFunctions;          // Job function filter
private String keywordSearch;               // Partial keyword search

// Helper methods
public boolean hasKeywordFilters() {
    return (keywords != null && !keywords.isEmpty()) ||
           (managementLevels != null && !managementLevels.isEmpty()) ||
           (departments != null && !departments.isEmpty()) ||
           (jobFunctions != null && !jobFunctions.isEmpty());
}

// Add to CompanySearchRequest.java
private List<String> keywords;
private List<String> industries;            // Company industry keywords
private String keywordSearch;
```

#### 3.2 Create Keyword DTOs
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordCategoryDto {
    private Long id;
    private String name;
    private String slug;
    private String icon;
    private String type;
    private Integer sortOrder;
    private List<KeywordCategoryDto> children;
    private List<KeywordDto> keywords;
    private Integer totalKeywords;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordDto {
    private Long id;
    private String name;
    private String slug;
    private String categoryName;
    private String[] aliases;
    private Integer usageCount;
    private Boolean isTrending;
    private Boolean isFeatured;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordFilterResponse {
    private List<KeywordCategoryDto> categories;
    private List<KeywordDto> trending;
    private List<KeywordDto> featured;
    private Map<String, Integer> usageStats;
}
```

#### 3.3 Update PersonDto and CompanyDto
```java
// Add to PersonDto.java
private String[] keywords;

// Add to CompanyDto.java
private String[] keywords;
```

---

### 🗃️ **Task 4: Repository Layer Updates**

#### 4.1 Create Keyword Repositories
```java
@Repository
public interface KeywordCategoryRepository extends JpaRepository<KeywordCategory, Long> {
    
    @Query("SELECT kc FROM KeywordCategory kc WHERE kc.parent IS NULL ORDER BY kc.sortOrder")
    List<KeywordCategory> findRootCategories();
    
    @Query("SELECT kc FROM KeywordCategory kc WHERE kc.slug = :slug")
    Optional<KeywordCategory> findBySlug(@Param("slug") String slug);
    
    @Query("SELECT kc FROM KeywordCategory kc WHERE kc.isActive = true ORDER BY kc.sortOrder")
    List<KeywordCategory> findActiveCategories();
}

@Repository
public interface KeywordRepository extends JpaRepository<Keyword, Long> {
    
    @Query("SELECT k FROM Keyword k WHERE k.category.slug = :categorySlug ORDER BY k.usageCount DESC")
    List<Keyword> findByCategorySlug(@Param("categorySlug") String categorySlug);
    
    @Query("SELECT k FROM Keyword k WHERE k.isTrending = true ORDER BY k.usageCount DESC")
    List<Keyword> findTrendingKeywords(Pageable pageable);
    
    @Query("SELECT k FROM Keyword k WHERE LOWER(k.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "EXISTS (SELECT 1 FROM unnest(k.aliases) alias WHERE LOWER(alias) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Keyword> searchKeywords(@Param("query") String query);
    
    @Modifying
    @Query("UPDATE Keyword k SET k.usageCount = k.usageCount + 1 WHERE k.slug IN :slugs")
    void incrementUsageCount(@Param("slugs") List<String> slugs);
}
```

#### 4.2 Update PersonRepository with Keyword Queries
```java
// Add to PersonRepository.java

/**
 * Find people by exact keywords (must have ALL keywords)
 */
@Query("SELECT p FROM Person p WHERE p.keywords @> CAST(:keywords AS text[])")
Page<Person> findByAllKeywords(@Param("keywords") String[] keywords, Pageable pageable);

/**
 * Find people by any keywords (must have ANY keyword)
 */
@Query("SELECT p FROM Person p WHERE p.keywords && CAST(:keywords AS text[])")
Page<Person> findByAnyKeywords(@Param("keywords") String[] keywords, Pageable pageable);

/**
 * Find people by management level keywords
 */
@Query("SELECT p FROM Person p WHERE " +
       "EXISTS (SELECT 1 FROM unnest(p.keywords) keyword WHERE keyword = ANY(:levels))")
Page<Person> findByManagementLevels(@Param("levels") String[] levels, Pageable pageable);

/**
 * Find people by department/function keywords
 */
@Query("SELECT p FROM Person p WHERE " +
       "EXISTS (SELECT 1 FROM unnest(p.keywords) keyword WHERE keyword = ANY(:departments))")
Page<Person> findByDepartments(@Param("departments") String[] departments, Pageable pageable);

/**
 * Complex keyword search with management level and departments
 */
@Query("SELECT p FROM Person p WHERE " +
       "(:managementLevels IS NULL OR EXISTS (SELECT 1 FROM unnest(p.keywords) keyword WHERE keyword = ANY(:managementLevels))) AND " +
       "(:departments IS NULL OR EXISTS (SELECT 1 FROM unnest(p.keywords) keyword WHERE keyword = ANY(:departments)))")
Page<Person> findByKeywordFilters(@Param("managementLevels") String[] managementLevels,
                                  @Param("departments") String[] departments,
                                  Pageable pageable);

/**
 * Full-text search on keywords
 */
@Query(value = "SELECT * FROM people WHERE array_to_string(keywords, ' ') ILIKE %:search%", 
       nativeQuery = true)
Page<Person> searchByKeywordText(@Param("search") String search, Pageable pageable);
```

---

### 🔧 **Task 5: Service Layer Implementation**

#### 5.1 Create KeywordService
```java
@Service
public interface KeywordService {
    
    /**
     * Get complete keyword taxonomy
     */
    List<KeywordCategoryDto> getKeywordTaxonomy();
    
    /**
     * Get keywords by category slug
     */
    List<KeywordDto> getKeywordsByCategory(String categorySlug);
    
    /**
     * Search keywords by name
     */
    List<KeywordDto> searchKeywords(String query);
    
    /**
     * Get trending keywords
     */
    List<KeywordDto> getTrendingKeywords(int limit);
    
    /**
     * Get filter options for frontend
     */
    KeywordFilterResponse getFilterOptions();
    
    /**
     * Update keyword usage statistics
     */
    void updateKeywordUsage(List<String> keywords);
    
    /**
     * Extract keywords from text (job titles, descriptions)
     */
    String[] extractKeywords(String text, String context);
}

@Service
@RequiredArgsConstructor
@Slf4j
public class KeywordServiceImpl implements KeywordService {
    
    private final KeywordCategoryRepository categoryRepository;
    private final KeywordRepository keywordRepository;
    private final KeywordMapper keywordMapper;
    
    @Override
    @Transactional(readOnly = true)
    public List<KeywordCategoryDto> getKeywordTaxonomy() {
        List<KeywordCategory> rootCategories = categoryRepository.findRootCategories();
        return keywordMapper.toDtoList(rootCategories);
    }
    
    @Override
    @Transactional
    public void updateKeywordUsage(List<String> keywords) {
        if (keywords != null && !keywords.isEmpty()) {
            keywordRepository.incrementUsageCount(keywords);
        }
    }
    
    @Override
    public String[] extractKeywords(String text, String context) {
        // Implementation for extracting keywords from job titles, descriptions
        return KeywordExtractor.extractKeywords(text, context);
    }
}
```

#### 5.2 Update PersonService with Keyword Filtering
```java
// Add to PersonServiceImpl.java

private Specification<Person> buildPersonSpecification(SearchRequest searchRequest) {
    return (root, query, criteriaBuilder) -> {
        var predicates = new ArrayList<Predicate>();
        
        // Existing filters...
        
        // Keyword filters
        if (searchRequest.getKeywords() != null && !searchRequest.getKeywords().isEmpty()) {
            // Must have ALL specified keywords
            for (String keyword : searchRequest.getKeywords()) {
                predicates.add(criteriaBuilder.isMember(keyword, root.get("keywords")));
            }
        }
        
        // Management level filter (single-select)
        if (searchRequest.getManagementLevels() != null && !searchRequest.getManagementLevels().isEmpty()) {
            Predicate[] levelPredicates = searchRequest.getManagementLevels()
                .stream()
                .map(level -> criteriaBuilder.isMember(level, root.get("keywords")))
                .toArray(Predicate[]::new);
            predicates.add(criteriaBuilder.or(levelPredicates));
        }
        
        // Department/function filter (multi-select)
        if (searchRequest.getDepartments() != null && !searchRequest.getDepartments().isEmpty()) {
            Predicate[] deptPredicates = searchRequest.getDepartments()
                .stream()
                .map(dept -> criteriaBuilder.isMember(dept, root.get("keywords")))
                .toArray(Predicate[]::new);
            predicates.add(criteriaBuilder.or(deptPredicates));
        }
        
        // Keyword text search
        if (searchRequest.getKeywordSearch() != null && !searchRequest.getKeywordSearch().trim().isEmpty()) {
            // Full-text search on keywords array
            predicates.add(criteriaBuilder.isTrue(
                criteriaBuilder.function("keyword_text_search", Boolean.class,
                    root.get("keywords"), 
                    criteriaBuilder.literal(searchRequest.getKeywordSearch()))
            ));
        }
        
        return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
    };
}
```

---

### 🌐 **Task 6: Controller Layer**

#### 6.1 Create KeywordController
```java
@RestController
@RequestMapping("/api/keywords")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class KeywordController {
    
    private final KeywordService keywordService;
    
    @GetMapping("/taxonomy")
    public ResponseEntity<ApiResponse<List<KeywordCategoryDto>>> getKeywordTaxonomy() {
        List<KeywordCategoryDto> taxonomy = keywordService.getKeywordTaxonomy();
        return ResponseEntity.ok(ApiResponse.success(taxonomy));
    }
    
    @GetMapping("/filter-options")
    public ResponseEntity<ApiResponse<KeywordFilterResponse>> getFilterOptions() {
        KeywordFilterResponse options = keywordService.getFilterOptions();
        return ResponseEntity.ok(ApiResponse.success(options));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<KeywordDto>>> searchKeywords(
            @RequestParam String query) {
        List<KeywordDto> keywords = keywordService.searchKeywords(query);
        return ResponseEntity.ok(ApiResponse.success(keywords));
    }
    
    @GetMapping("/trending")
    public ResponseEntity<ApiResponse<List<KeywordDto>>> getTrendingKeywords(
            @RequestParam(defaultValue = "20") int limit) {
        List<KeywordDto> keywords = keywordService.getTrendingKeywords(limit);
        return ResponseEntity.ok(ApiResponse.success(keywords));
    }
    
    @PostMapping("/usage")
    public ResponseEntity<ApiResponse<Void>> updateKeywordUsage(
            @RequestBody List<String> keywords) {
        keywordService.updateKeywordUsage(keywords);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
```

#### 6.2 Update PersonController
```java
// Add to PersonController.java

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
```

---

### 🔄 **Task 7: Data Migration & Population**

#### 7.1 Create Data Migration Service
```java
@Service
@RequiredArgsConstructor
@Slf4j
public class KeywordMigrationService {
    
    private final PersonRepository personRepository;
    private final CompanyRepository companyRepository;
    private final KeywordService keywordService;
    
    @Transactional
    public void migrateExistingData() {
        log.info("Starting keyword migration for existing data");
        
        // Migrate person keywords
        migratePersonKeywords();
        
        // Migrate company keywords
        migrateCompanyKeywords();
        
        log.info("Keyword migration completed");
    }
    
    private void migratePersonKeywords() {
        List<Person> people = personRepository.findAll();
        
        for (Person person : people) {
            String[] keywords = extractPersonKeywords(person);
            person.setKeywords(keywords);
            personRepository.save(person);
        }
    }
    
    private String[] extractPersonKeywords(Person person) {
        Set<String> keywords = new HashSet<>();
        
        // Extract from title
        if (person.getTitle() != null) {
            keywords.addAll(extractKeywordsFromTitle(person.getTitle()));
        }
        
        // Extract from functions
        if (person.getFunctions() != null) {
            keywords.addAll(extractKeywordsFromFunctions(person.getFunctions()));
        }
        
        // Add seniority as keyword
        if (person.getSeniority() != null) {
            keywords.add(person.getSeniority().name().toLowerCase());
        }
        
        return keywords.toArray(new String[0]);
    }
    
    private Set<String> extractKeywordsFromTitle(String title) {
        // Logic to extract management level and job function keywords from titles
        Set<String> keywords = new HashSet<>();
        String lowerTitle = title.toLowerCase();
        
        // Management level detection
        if (lowerTitle.contains("ceo") || lowerTitle.contains("chief executive")) {
            keywords.add("executive");
        } else if (lowerTitle.contains("cto") || lowerTitle.contains("chief technology")) {
            keywords.add("executive");
            keywords.add("information-technology");
        } else if (lowerTitle.contains("director")) {
            keywords.add("director");
        } else if (lowerTitle.contains("manager")) {
            keywords.add("manager");
        } else if (lowerTitle.contains("senior")) {
            keywords.add("senior");
        } else if (lowerTitle.contains("junior") || lowerTitle.contains("entry")) {
            keywords.add("entry");
        }
        
        // Job function detection
        if (lowerTitle.contains("engineer") || lowerTitle.contains("developer")) {
            keywords.add("software-development");
        } else if (lowerTitle.contains("marketing")) {
            keywords.add("marketing");
        } else if (lowerTitle.contains("sales")) {
            keywords.add("sales");
        } else if (lowerTitle.contains("finance")) {
            keywords.add("finance");
        }
        // ... more keyword extraction logic
        
        return keywords;
    }
}
```

---

### 📈 **Task 8: Testing & Validation**

#### 8.1 Unit Tests
```java
@ExtendWith(MockitoExtension.class)
class KeywordServiceTest {
    
    @Mock
    private KeywordCategoryRepository categoryRepository;
    
    @Mock
    private KeywordRepository keywordRepository;
    
    @InjectMocks
    private KeywordServiceImpl keywordService;
    
    @Test
    void shouldReturnKeywordTaxonomy() {
        // Test implementation
    }
    
    @Test
    void shouldSearchKeywordsByQuery() {
        // Test implementation
    }
}

@ExtendWith(MockitoExtension.class)
class PersonServiceKeywordTest {
    
    @Test
    void shouldFilterPeopleByKeywords() {
        // Test keyword filtering
    }
    
    @Test
    void shouldFilterByManagementLevel() {
        // Test management level filtering
    }
}
```

#### 8.2 Integration Tests
```java
@SpringBootTest
@TestPropertySource(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class KeywordIntegrationTest {
    
    @Test
    void shouldSearchPeopleWithKeywordFilters() {
        // End-to-end keyword search test
    }
}
```

---

## ⏱️ **Estimated Timeline**

| Task | Estimated Time | Priority |
|------|---------------|----------|
| Database Schema Updates | 1 day | High |
| Entity Updates | 0.5 day | High |
| DTO Updates | 0.5 day | High |
| Repository Updates | 1 day | High |
| Service Implementation | 2 days | High |
| Controller Implementation | 1 day | Medium |
| Data Migration | 1.5 days | Medium |
| Testing | 1.5 days | Medium |
| **Total** | **8 days** | |

---

## 🎯 **Acceptance Criteria**

### ✅ **Must Have**
- [ ] Users can filter people by management level (single-select)
- [ ] Users can filter people by department/job function (multi-select)
- [ ] Keyword taxonomy API returns structured categories
- [ ] Search performance under 500ms for keyword filters
- [ ] Existing data migrated with extracted keywords

### 🎨 **Nice to Have**
- [ ] Trending keywords based on usage
- [ ] Keyword suggestions during search
- [ ] Auto-extraction of keywords from job descriptions
- [ ] Keyword analytics dashboard (admin)

---

## 🚀 **Deployment Steps**

1. **Database Migration**: Run schema updates in production
2. **Deploy Backend**: Deploy new API endpoints
3. **Data Migration**: Run keyword extraction for existing records
4. **Frontend Integration**: Connect frontend with new APIs
5. **Testing**: Validate functionality in production
6. **Monitoring**: Track keyword search performance

---

## 📊 **Success Metrics**

- **Performance**: Keyword searches complete in <500ms
- **Usage**: 70% of searches use keyword filters within 30 days
- **Data Quality**: 90% of records have relevant keywords
- **User Experience**: Keyword filter reduces search time by 40%
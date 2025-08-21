# Keyword Filtering API Documentation

## Overview
This document describes the new keyword filtering API endpoints that allow users to filter people and companies by management level and department/job function keywords.

## Authentication
All endpoints require authentication with a valid JWT token and USER or ADMIN role.

---

## Keyword Management Endpoints

### 1. Get Keyword Taxonomy
Get the complete keyword hierarchy with categories and keywords.

**Endpoint:** `GET /api/keywords/taxonomy`

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "Management Level",
      "slug": "management-level",
      "icon": "👔",
      "type": "single-select",
      "sortOrder": 1,
      "isActive": true,
      "children": [],
      "keywords": [
        {
          "id": 1,
          "name": "Entry",
          "slug": "entry",
          "aliases": ["junior", "associate", "trainee", "intern"],
          "usageCount": 15420
        }
      ],
      "totalKeywords": 10
    }
  ]
}
```

### 2. Get Filter Options
Get organized filter options for the frontend.

**Endpoint:** `GET /api/keywords/filter-options`

**Response:**
```json
{
  "success": true,
  "data": {
    "categories": [...],
    "trending": [...],
    "featured": [...],
    "totalKeywords": 150,
    "totalCategories": 15
  }
}
```

### 3. Search Keywords
Search for keywords by query string.

**Endpoint:** `GET /api/keywords/search?query={query}`

**Parameters:**
- `query` (required): Search query string

**Example:** `GET /api/keywords/search?query=engineer`

### 4. Get Keyword Suggestions
Get keyword suggestions for autocomplete.

**Endpoint:** `GET /api/keywords/suggestions?query={query}&limit={limit}`

**Parameters:**
- `query` (required): Partial input string
- `limit` (optional): Maximum number of suggestions (default: 10)

**Example:** `GET /api/keywords/suggestions?query=eng&limit=5`

### 5. Get Trending Keywords
Get trending keywords based on usage.

**Endpoint:** `GET /api/keywords/trending?limit={limit}`

**Parameters:**
- `limit` (optional): Maximum number of keywords (default: 20)

### 6. Get Featured Keywords
Get featured/promoted keywords.

**Endpoint:** `GET /api/keywords/featured?limit={limit}`

**Parameters:**
- `limit` (optional): Maximum number of keywords (default: 20)

### 7. Get Popular Keywords
Get keywords with high usage counts.

**Endpoint:** `GET /api/keywords/popular?minUsageCount={count}&limit={limit}`

**Parameters:**
- `minUsageCount` (optional): Minimum usage count (default: 1000)
- `limit` (optional): Maximum number of keywords (default: 20)

### 8. Get Keywords by Category
Get all keywords in a specific category.

**Endpoint:** `GET /api/keywords/category/{categorySlug}`

**Parameters:**
- `categorySlug`: Category slug (e.g., "management-level", "engineering-technical")

**Example:** `GET /api/keywords/category/management-level`

### 9. Get Keywords by Category Type
Get keywords by category type (management-level or department-job-function).

**Endpoint:** `GET /api/keywords/type/{categoryType}`

**Parameters:**
- `categoryType`: "management-level" or "department-job-function"

### 10. Update Keyword Usage
Update usage statistics when keywords are used in searches.

**Endpoint:** `POST /api/keywords/usage`

**Request Body:**
```json
["executive", "software-development", "marketing"]
```

### 11. Validate Keywords
Check if keywords exist in the system.

**Endpoint:** `POST /api/keywords/validate`

**Request Body:**
```json
["executive", "invalid-keyword", "sales"]
```

**Response:**
```json
{
  "success": true,
  "data": false
}
```

### 12. Extract Keywords
Utility endpoint to extract keywords from text.

**Endpoint:** `POST /api/keywords/extract?text={text}&context={context}`

**Parameters:**
- `text` (required): Text to extract keywords from
- `context` (optional): Context hint (default: "general")

---

## People Search Endpoints with Keywords

### 1. Enhanced People Search
The existing search endpoint now supports keyword filtering.

**Endpoint:** `GET /api/people/search`

**New Parameters:**
- `keywords`: Array of exact keywords (must have ALL)
- `managementLevels`: Array of management level keywords (must have ANY)
- `departments`: Array of department keywords (must have ANY)  
- `jobFunctions`: Array of job function keywords (must have ANY)
- `keywordSearch`: Partial text search in keywords

**Example:**
```
GET /api/people/search?managementLevels=director,manager&departments=engineering-technical,product&page=0&size=20
```

### 2. Get People by Keyword
Find people with a specific keyword.

**Endpoint:** `GET /api/people/keywords/{keyword}?page={page}&size={size}`

**Parameters:**
- `keyword`: Specific keyword slug
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 20)

**Example:** `GET /api/people/keywords/software-development?page=0&size=20`

### 3. Get People by Management Level
Find people by management level.

**Endpoint:** `GET /api/people/management-level/{level}?page={page}&size={size}`

**Parameters:**
- `level`: Management level keyword (e.g., "director", "manager", "senior")
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 20)

**Example:** `GET /api/people/management-level/executive?page=0&size=20`

---

## Example Use Cases

### 1. Filter by Management Level (Single-select)
Find all Directors and VPs:
```
GET /api/people/search?managementLevels=director,vp
```

### 2. Filter by Department (Multi-select)
Find people in Engineering or Product departments:
```
GET /api/people/search?departments=engineering-technical,product
```

### 3. Combined Filters
Find Senior-level people in Marketing or Sales:
```
GET /api/people/search?managementLevels=senior&departments=marketing,sales
```

### 4. Keyword Text Search
Find people with keywords containing "software":
```
GET /api/people/search?keywordSearch=software
```

### 5. Complex Search
Search for "John" with title containing "Engineer" who are Senior level in Engineering:
```
GET /api/people/search?searchTerm=John&title=Engineer&managementLevels=senior&departments=engineering-technical
```

---

## Response Format

All endpoints follow the standard API response format:

```json
{
  "success": true,
  "data": { ... },
  "message": "Optional message",
  "timestamp": "2025-01-21T10:30:00Z"
}
```

For paginated responses:
```json
{
  "success": true,
  "data": {
    "content": [...],
    "page": 0,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8,
    "first": true,
    "last": false,
    "empty": false,
    "numberOfElements": 20
  }
}
```

---

## Error Handling

Standard HTTP status codes are used:
- `200`: Success
- `400`: Bad Request (validation errors)
- `401`: Unauthorized
- `403`: Forbidden
- `404`: Not Found
- `500`: Internal Server Error

Error response format:
```json
{
  "success": false,
  "message": "Error description",
  "timestamp": "2025-01-21T10:30:00Z"
}
```

---

## Performance Notes

- Keyword searches use PostgreSQL GIN indexes for fast array operations
- Full-text search on keywords uses PostgreSQL's built-in capabilities
- Pagination is recommended for large result sets
- Usage statistics are updated asynchronously
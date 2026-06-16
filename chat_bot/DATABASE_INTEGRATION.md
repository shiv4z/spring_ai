# Database Integration Guide

## Overview

Your chatbot now supports **hybrid querying** - it can answer questions from both:
1. **Uploaded documents** (RAG - Retrieval Augmented Generation)
2. **Database tables** (Direct SQL queries)

## Features

### 1. Hybrid Chat Service
Automatically routes queries to the appropriate service:
- Database queries: "How many plans are created?", "Count active projects"
- Document queries: Questions about uploaded PDF content

### 2. Database Query Capabilities

The chatbot can now answer questions like:
- "How many plans are created?"
- "Count total plans"
- "How many active plans?"
- "Show me plan statistics"

## API Endpoints

### 1. Hybrid Query (⭐ Recommended - Works for Both!)
```bash
POST /api/chat/query
Content-Type: application/json

{
  "question": "How many plans are created?"  # Database query
}

OR

{
  "question": "What does the document say?"  # RAG query
}
```

**This single endpoint intelligently routes to:**
- **Database** if question contains 2+ database keywords (how many, count, plan, etc.)
- **RAG** if question is about document content

**Response:**
```
"There are 0 total plans in the system."
```
OR
```
"According to the document, the process involves..."
```

### 2. Direct Database Query (Optional)
```bash
POST /api/database/query
Content-Type: application/json

{
  "question": "How many active plans?"
}
```

**Response:**
```json
{
  "message": "There are 0 active plans in the system.",
  "count": 0,
  "type": "count"
}
```

### 3. RAG Streaming (Optional - Documents Only)
```bash
POST /api/chat
Content-Type: application/json

{
  "question": "What is mentioned in the uploaded document?"
}
```

**Response:** Server-Sent Events (streaming)

## Adding More Tables

To add support for additional tables:

### Step 1: Create Entity
```java
@Entity
@Table(name = "your_table", schema = "atmanirbhar")
public class YourEntity {
    // Define fields matching your table columns
}
```

### Step 2: Create Repository
```java
@Repository
public interface YourRepository extends JpaRepository<YourEntity, Long> {
    @Query("SELECT COUNT(*) FROM YourEntity")
    long countAll();
}
```

### Step 3: Update DatabaseQueryService
Add query handling logic in `DatabaseQueryServiceImpl`:

```java
private Map<String, Object> handleYourTableQueries(String query) {
    Map<String, Object> result = new HashMap<>();
    
    if (query.contains("your keyword")) {
        long count = yourRepository.countAll();
        result.put("message", String.format("Found %d records", count));
        result.put("count", count);
    }
    
    return result;
}
```

### Step 4: Update Keyword Detection
Add keywords to `HybridChatServiceImpl`:

```java
private static final List<String> DATABASE_KEYWORDS = Arrays.asList(
    "how many", "count", "total",
    "plan", "project", "your_new_keyword"
);
```

## Query Examples

### Database Queries
- "How many plans are created?"
- "Count total plans in the system"
- "Show me active plans count"
- "How many projects for financial year 2024?"
- "Total plans by state code 10"

### Document Queries
- "What is the process described in the document?"
- "Explain the guidelines mentioned"
- "Summarize the uploaded PDF"

## Advanced: LLM-Generated SQL

For production, consider using LLM to generate SQL from natural language:

```java
public String generateSqlWithLLM(String naturalLanguageQuery) {
    String prompt = """
        Convert this natural language query to SQL for PostgreSQL:
        
        Schema: atmanirbhar.plan (plan_code, project_name, is_active, fin_year, state_code)
        
        Query: %s
        
        Return only the SQL query, no explanation.
        """.formatted(naturalLanguageQuery);
    
    return chatClient.prompt().user(prompt).call().content();
}
```

## Security Considerations

1. **SQL Injection Prevention**: Current implementation uses JPA repositories (safe)
2. **Query Validation**: Validate user input before executing
3. **Rate Limiting**: Implement rate limiting for database queries
4. **Access Control**: Add authentication/authorization
5. **Query Complexity**: Limit query complexity to prevent performance issues

## Configuration

Add to `application.yml`:

```yaml
app:
  database:
    query-timeout: 30000  # 30 seconds
    max-results: 1000
    enable-sql-generation: false  # Enable LLM SQL generation
```

## Testing

Test database queries:

```bash
# Test plan count
curl -X POST http://localhost:8080/api/database/query \
  -H "Content-Type: application/json" \
  -d '{"question": "How many plans are created?"}'

# Test hybrid routing
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"question": "Count active plans"}'
```

## Monitoring

Monitor database query performance:
- Check logs for query execution times
- Use `/actuator/metrics` to track query counts
- Set up alerts for slow queries

## Future Enhancements

1. **Natural Language to SQL**: Use LLM to generate complex SQL
2. **Query Caching**: Cache frequent queries
3. **Query History**: Store and analyze query patterns
4. **Multi-table Joins**: Support complex queries across tables
5. **Data Visualization**: Return charts/graphs for numeric data
6. **Export Results**: Allow CSV/Excel export of query results

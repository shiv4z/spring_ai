# Usage Examples

## Hybrid Query Endpoint (Recommended)

The `/api/chat/query` endpoint **automatically routes** to either database or RAG based on your question.

### Database Queries (Auto-detected)

Questions with database keywords like "how many", "count", "total", "plan", "project":

```bash
# Example 1: Count plans
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"question": "How many plans are created?"}'
```
**Response:** `"No plans have been created yet."` or `"There are 25 total plans in the system."`

```bash
# Example 2: Active plans
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"question": "Count total active plans"}'
```
**Response:** `"There are 5 active plans in the system."`

### RAG Queries (Auto-detected)

Questions about uploaded document content:

```bash
# Example 1: Document summary
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the main topic of the uploaded document?"}'
```
**Response:** `"The main topic discusses..."`

```bash
# Example 2: Specific information
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"question": "Explain the implementation guidelines mentioned in the PDF"}'
```
**Response:** `"According to the document, the implementation guidelines are..."`

## How Routing Works

The system detects **database keywords**:
- "how many", "count", "total", "number of"
- "plan", "project", "created", "active"
- "financial year", "state", "local body", "status"

**If 2+ keywords match** → Routes to **Database**  
**If fewer than 2 keywords** → Routes to **RAG**

### Examples:

| Question | Keywords Matched | Routes To |
|----------|------------------|-----------|
| "How many plans are created?" | "how many", "plan", "created" (3) | Database |
| "Count total active plans" | "count", "total", "active", "plan" (4) | Database |
| "What does the document say?" | None (0) | RAG |
| "Explain the process" | None (0) | RAG |
| "Show me plan details" | "show", "plan" (2) | Database |

## Direct Endpoints (Optional)

### Database Only
```bash
curl -X POST http://localhost:8080/api/database/query \
  -H "Content-Type: application/json" \
  -d '{"question": "How many active plans?"}'
```

**Response:**
```json
{
  "message": "There are 5 active plans in the system.",
  "count": 5,
  "type": "count"
}
```

### RAG Streaming Only
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the main topic of the document?"}'
```

**Response:** (Server-Sent Events - Streaming)
```
data: The
data: main
data: topic
data: is...
```

## Document Upload

Before using RAG queries, upload a document:

```bash
curl -X POST http://localhost:8080/api/document/upload \
  -F "file=@/path/to/document.pdf"
```

**Response:**
```json
{
  "message": "Document accepted for processing",
  "fileName": "document.pdf",
  "fileSize": 1024000,
  "status": "PROCESSING"
}
```

### JSON Conversion Feature

The uploaded PDF text is automatically converted to structured JSON format before storage (enabled by default).

**Configuration:** Set `app.ingestion.enable-json-conversion=true` in `application.yml`

**Benefits:**
- Better structured data retrieval
- Enhanced entity extraction
- Improved query matching

**Example:** A PDF page containing "John Doe joined Acme Corp on Jan 15, 2023" will be converted to:
```json
{
  "fileName": "employee.pdf",
  "pageNumber": 1,
  "content": "John Doe joined Acme Corp...",
  "extractedData": {
    "entities": ["John Doe", "Acme Corp"],
    "dates": ["January 15, 2023"],
    "key_facts": ["John Doe joined as employee"]
  }
}
```

See [JSON_CONVERSION.md](JSON_CONVERSION.md) for detailed documentation.

## Complete Workflow Example

### 1. Upload Document
```bash
curl -X POST http://localhost:8080/api/document/upload \
  -F "file=@user_manual.pdf"
```

### 2. Query Database
```bash
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"question": "How many total plans?"}'
```
→ **Routes to Database**

### 3. Query Document
```bash
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"question": "What are the user manual instructions?"}'
```
→ **Routes to RAG**

### 4. Mixed Query
```bash
curl -X POST http://localhost:8080/api/chat/query \
  -H "Content-Type: application/json" \
  -d '{"question": "Show me the plan implementation process"}'
```
→ **Routes to Database** (keywords: "show", "plan")

## Health Check

```bash
curl http://localhost:8080/api/health
```

**Response:**
```json
{
  "status": "UP",
  "service": "chat-bot"
}
```

## API Documentation

Access Swagger UI:
```
http://localhost:8080/swagger-ui.html
```

## Testing Scenarios

### Scenario 1: Empty Database + No Documents
**Query:** "How many plans are created?"  
**Routes To:** Database  
**Response:** "No plans have been created yet."

**Query:** "What does the document say?"  
**Routes To:** RAG  
**Response:** "I don't have enough context to answer that question."

### Scenario 2: With Database Data
**Query:** "Count active plans"  
**Routes To:** Database  
**Response:** "There are 10 active plans in the system."

### Scenario 3: With Uploaded Document
**Query:** "Summarize the uploaded document"  
**Routes To:** RAG  
**Response:** "The document discusses..." (based on PDF content)

### Scenario 4: Ambiguous Query
**Query:** "Tell me about the system"  
**Routes To:** RAG (only 0-1 database keywords)  
**Response:** Based on uploaded documents

**Query:** "Show me total plans in the system"  
**Routes To:** Database (keywords: "show", "total", "plan")  
**Response:** "There are 25 total plans in the system."

## Key Points

✅ **Use `/api/chat/query` for everything** - It's smart enough to route correctly  
✅ **Database queries** need 2+ database keywords  
✅ **RAG queries** work with any question about documents  
✅ **Upload documents first** before asking RAG questions  
✅ **Streaming available** at `/api/chat` for RAG only

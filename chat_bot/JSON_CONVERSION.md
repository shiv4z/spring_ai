# JSON Conversion Feature

## Overview
The JSON conversion feature transforms extracted PDF text into structured JSON format before storing it in the vector database. This provides better data organization and enables more precise retrieval during RAG queries.

## How It Works

### Workflow
1. **PDF Upload** → Document is uploaded via `/api/document/upload`
2. **Text Extraction** → PDF text is extracted page by page using PDFBox
3. **JSON Conversion** → Extracted text is converted to structured JSON using AI (NEW STEP)
4. **Chunking** → JSON content is chunked for optimal vector storage
5. **Vector Storage** → Chunks are stored in PostgreSQL with pgvector

### JSON Structure
The AI converts raw text into a structured format containing:
- **fileName**: Original document name
- **pageNumber**: Page number in the document
- **content**: Original text content
- **extractedData**: Structured information including:
  - entities (people, organizations, locations)
  - dates
  - numbers
  - key_facts

## Configuration

### Enable/Disable JSON Conversion
```yaml
app:
  ingestion:
    enable-json-conversion: true  # Set to false to disable
```

### Environment Variable
```bash
ENABLE_JSON_CONVERSION=true
```

## Benefits

1. **Structured Data**: Raw text is organized into meaningful JSON fields
2. **Better Retrieval**: Queries can match against structured entities and facts
3. **Metadata Enrichment**: Additional context is extracted and preserved
4. **Flexibility**: Can be enabled/disabled without code changes
5. **Fallback**: If conversion fails, original text is used automatically

## Example

### Input (Raw PDF Text)
```
John Doe joined Acme Corp on January 15, 2023 as Senior Engineer.
The salary is $120,000 per year.
```

### Output (JSON Format)
```json
{
  "fileName": "employee_record.pdf",
  "pageNumber": 1,
  "content": "John Doe joined Acme Corp on January 15, 2023...",
  "extractedData": {
    "entities": ["John Doe", "Acme Corp"],
    "dates": ["January 15, 2023"],
    "numbers": ["120,000"],
    "key_facts": [
      "John Doe is a Senior Engineer",
      "Salary is $120,000 per year"
    ]
  }
}
```

## API Changes

### Upload Endpoint
No changes to the API contract. The endpoint remains the same:

```bash
POST /api/document/upload
Content-Type: multipart/form-data

file: [PDF file]
```

### Response
The metadata now includes an additional field:
```json
{
  "fileName": "test.pdf",
  "pageNumber": 1,
  "chunkIndex": 0,
  "isJsonFormat": true
}
```

## Performance Considerations

- JSON conversion adds processing time (AI inference per page)
- Async processing ensures upload endpoint remains responsive
- Failed conversions fallback to original text automatically
- Recommended for documents where structured extraction is valuable

## Troubleshooting

### Conversion Failures
Check logs for warnings:
```
WARN - JSON conversion failed for page 3, using original text
```

### Disable if Needed
Set `enable-json-conversion: false` in application.yml

## Future Enhancements

- Custom JSON schemas per document type
- Field-specific extraction templates
- Validation of generated JSON
- Metadata-based retrieval optimization

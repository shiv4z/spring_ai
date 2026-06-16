# Wait for processing to complete
Write-Host "Waiting for PDF processing to complete..."
Start-Sleep -Seconds 30

# Query to check stored content
Write-Host "`nQuerying the database for stored JSON content..."

$query = @"
SELECT content, metadata 
FROM vector_store 
WHERE metadata->>'fileName' = 'AuditOnlineUserManual.pdf' 
LIMIT 3;
"@

# Using psql to query
$env:PGPASSWORD = "postgres"
psql -U postgres -d ragdb -c $query

Write-Host "`n`nSample query complete!"

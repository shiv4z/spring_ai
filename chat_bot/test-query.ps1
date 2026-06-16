# Test query after PDF upload
Write-Host "Testing RAG query on uploaded PDF..."

$body = @{
    question = "What is AuditOnline?"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod `
        -Uri "http://localhost:8080/api/chat/query" `
        -Method POST `
        -ContentType "application/json" `
        -Body $body

    Write-Host "`nResponse:"
    Write-Host $response
} catch {
    Write-Host "Error: $_"
}

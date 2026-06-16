package com.chat.bot.rest;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chat.bot.dto.ChatRequest;
import com.chat.bot.service.DatabaseQueryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/database")
@RequiredArgsConstructor
@Validated
@Tag(name = "Database Query", description = "Direct database query APIs")
public class DatabaseQueryController {

    private final DatabaseQueryService databaseQueryService;

    @PostMapping("/query")
    @Operation(summary = "Query Database", description = "Execute natural language queries against the database")
    @ApiResponse(responseCode = "200", description = "Query result")
    public ResponseEntity<Map<String, Object>> queryDatabase(@Valid @RequestBody ChatRequest request) {
        Map<String, Object> result = databaseQueryService.executeQuery(request.getQuestion());
        return ResponseEntity.ok(result);
    }
}

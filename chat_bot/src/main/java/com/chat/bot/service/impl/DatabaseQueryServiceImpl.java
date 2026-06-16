package com.chat.bot.service.impl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.chat.bot.repository.PlanRepository;
import com.chat.bot.service.DatabaseQueryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DatabaseQueryServiceImpl implements DatabaseQueryService {

    private final PlanRepository planRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> executeQuery(String naturalLanguageQuery) {
        Map<String, Object> result = new HashMap<>();
        String queryLower = naturalLanguageQuery.toLowerCase();

        try {
            if (queryLower.contains("plan") || queryLower.contains("project")) {
                return handlePlanQueries(queryLower);
            }

            result.put("message", "I can help you query the database. Try asking about plans, projects, or specific data.");
            result.put("type", "info");
            
        } catch (Exception ex) {
            result.put("error", "Failed to execute query");
            result.put("type", "error");
        }

        return result;
    }

    private Map<String, Object> handlePlanQueries(String query) {
        Map<String, Object> result = new HashMap<>();

        if (query.contains("how many") || query.contains("count") || query.contains("total")) {
            long count;
            
            if (query.contains("active")) {
                count = planRepository.countActivePlans();
                result.put("message", String.format("There are %d active plans in the system.", count));
            } else {
                count = planRepository.countAllPlans();
                result.put("message", String.format("There are %d total plans in the system.", count));
            }
            
            result.put("count", count);
            result.put("type", "count");
            
            if (count == 0) {
                result.put("message", "No plans have been created yet.");
            }
            
        } else if (query.contains("list") || query.contains("show")) {
            result.put("message", "To list plans, please specify criteria like financial year, state, or local body.");
            result.put("type", "info");
        } else {
            result.put("message", "I can tell you about plan counts, active plans, or plans by year/state/local body.");
            result.put("type", "info");
        }

        return result;
    }

    @Override
    public String generateSqlFromNaturalLanguage(String query) {
        String queryLower = query.toLowerCase();
        
        if (queryLower.contains("count") && queryLower.contains("plan")) {
            if (queryLower.contains("active")) {
                return "SELECT COUNT(DISTINCT plan_code) FROM atmanirbhar.plan WHERE is_active = true";
            }
            return "SELECT COUNT(DISTINCT plan_code) FROM atmanirbhar.plan";
        }
        
        return null;
    }
}

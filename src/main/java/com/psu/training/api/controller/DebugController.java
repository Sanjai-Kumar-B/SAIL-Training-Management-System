package com.psu.training.api.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
public class DebugController {

    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/tables/lifecycle")
    public List<Map<String, Object>> getLifecycle() {
        return jdbcTemplate.queryForList("SELECT * FROM program_lifecycle");
    }

    @GetMapping("/tables/programs")
    public List<Map<String, Object>> getPrograms() {
        return jdbcTemplate.queryForList("SELECT * FROM programs");
    }

    @GetMapping("/tables/nominations")
    public List<Map<String, Object>> getNominations() {
        return jdbcTemplate.queryForList("SELECT * FROM nominations");
    }

    @GetMapping("/tables/users")
    public List<Map<String, Object>> getUsers() {
        return jdbcTemplate.queryForList("SELECT * FROM users");
    }

    @GetMapping("/schema/employees")
    public List<Map<String, Object>> getEmployeeSchema() {
        return jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME, TYPE_NAME, COLUMN_SIZE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'EMPLOYEES'");
    }
}

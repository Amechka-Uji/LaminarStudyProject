package org.example.laminartest.Controller;

import lombok.RequiredArgsConstructor;
import org.example.laminartest.dataTransferObjects.ruleCreateRequest;
import org.example.laminartest.entity.dmnRule;
import org.example.laminartest.service.ruleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
public class ruleController {

    private final ruleService ruleService;

    @GetMapping
    public List<dmnRule> getAllRules() {
        return ruleService.getAllRules();
    }

    @PostMapping
    public ResponseEntity<?> addRule(@RequestBody ruleCreateRequest request) {
        return ResponseEntity.ok(ruleService.addRule(request));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<?> toggleRule(@PathVariable Long id) {
        ruleService.toggleRule(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRule(@PathVariable Long id) {
        ruleService.deleteRule(id);
        return ResponseEntity.ok().build();
    }
}
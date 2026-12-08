package org.example.laminartest.service;

import lombok.RequiredArgsConstructor;
import org.example.laminartest.dataTransferObjects.ruleCreateRequest;
import org.example.laminartest.entity.dmnRule;
import org.example.laminartest.repository.dmnRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ruleService {

    private final dmnRuleRepository ruleRepository;
    private final dynamicDmnCompiler dmnCompiler;
    private final dmnContradictionValidator contradictionValidator;
    private final dmnLaminarService dmnLaminarService;

    @Transactional
    public dmnRule addRule(ruleCreateRequest request) {
        var newCompiled = dmnCompiler.compileFromXml(
                request.getXmlContent(),
                request.getNamespace(),
                request.getModelName()
        );

        List<dmnRule> existingRules = ruleRepository.findByIsEnabledTrue();

        for (dmnRule existingRule : existingRules) {
            var existingCompiled = dmnCompiler.compileFromXml(
                    existingRule.getXmlContent(),
                    existingRule.getNamespace(),
                    existingRule.getModelName()
            );

            String error = contradictionValidator.checkContradiction(
                    newCompiled.runtime(), newCompiled.model(),
                    existingCompiled.runtime(), existingCompiled.model()
            );

            if (error != null) {
                throw new RuntimeException("Правило '" + request.getName() + "' конфликтует с существующим правилом '" + existingRule.getName() + "'. " + error);
            }
        }

        dmnRule newRule = new dmnRule();
        newRule.setName(request.getName());
        newRule.setXmlContent(request.getXmlContent());
        newRule.setNamespace(request.getNamespace());
        newRule.setModelName(request.getModelName());
        newRule.setIsEnabled(true);

        dmnRule saved = ruleRepository.save(newRule);
        dmnLaminarService.clearCache();
        return saved;
    }

    public List<dmnRule> getAllRules() {
        return ruleRepository.findAll();
    }

    @Transactional
    public void toggleRule(Long id) {
        dmnRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Правило не найдено"));
        rule.setIsEnabled(!rule.getIsEnabled());
        ruleRepository.save(rule);
        dmnLaminarService.clearCache();
    }

    @Transactional
    public void deleteRule(Long id) {
        ruleRepository.deleteById(id);
        dmnLaminarService.clearCache();
    }
}
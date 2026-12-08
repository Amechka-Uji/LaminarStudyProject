package org.example.laminartest.service;

import lombok.RequiredArgsConstructor;
import org.example.laminartest.entity.dmnRule;
import org.example.laminartest.repository.dmnRuleRepository;
import org.kie.dmn.api.core.DMNContext;
import org.kie.dmn.api.core.DMNResult;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class dmnLaminarService {

    private final dmnRuleRepository ruleRepository;
    private final dynamicDmnCompiler compiler;

    private final Map<Long, dynamicDmnCompiler.CompiledRule> compiledRulesCache = new ConcurrentHashMap<>();

    public boolean cousaten(List<String> listA, List<String> listB) {
        List<dmnRule> activeRules = ruleRepository.findByIsEnabledTrue();

        if (activeRules.isEmpty()) {
            return !Collections.disjoint(listA, listB);
        }

        for (dmnRule rule : activeRules) {
            dynamicDmnCompiler.CompiledRule compiledRule = compiledRulesCache.computeIfAbsent(
                    rule.getId(),
                    id -> compiler.compileFromXml(rule.getXmlContent(), rule.getNamespace(), rule.getModelName())
            );

            if (evaluate(compiledRule, listA, listB)) {
                return true;
            }
        }
        return false;
    }

    private boolean evaluate(dynamicDmnCompiler.CompiledRule compiledRule, List<String> listA, List<String> listB) {
        DMNContext context = compiledRule.runtime().newContext();
        context.set("listA", listA);
        context.set("listB", listB);

        DMNResult result = compiledRule.runtime().evaluateAll(compiledRule.model(), context);

        if (result.hasErrors()) {
            System.out.println("Errors DMN: " + result.getMessages());
            return false;
        }

        Boolean checkResult = (Boolean) result.getContext().get("CheckIntersection");
        return checkResult != null && checkResult;
    }

    public void clearCache() {
        compiledRulesCache.clear();
    }
}
package org.example.laminartest.service;

import org.kie.dmn.api.core.DMNContext;
import org.kie.dmn.api.core.DMNModel;
import org.kie.dmn.api.core.DMNResult;
import org.kie.dmn.api.core.DMNRuntime;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class dmnContradictionValidator {
    private static final List<TestCase> TEST_CASES = List.of(
            new TestCase(List.of(), List.of()),
            new TestCase(List.of("A"), List.of("B")),
            new TestCase(List.of("A"),List.of("A")),
            new TestCase(List.of("A", "B"), List.of("B", "C")),
            new TestCase(List.of("A", "B"), List.of("A")),
            new TestCase(List.of("A", "B", "C"), List.of("A", "B", "C"))
    );

    /**
     * Проверяет, противоречит ли новое правило существующему.
     * Возвращает null, если противоречий нет, или текст ошибки, если есть.
     */
    public String checkContradiction(DMNRuntime newRuleRuntime, DMNModel newRuleModel,
                                     DMNRuntime existingRuntime, DMNModel existingModel) {
        for (TestCase testCase : TEST_CASES) {
            boolean newResult = evaluate(newRuleRuntime, newRuleModel, testCase.listA, testCase.listB);
            boolean existingResult = evaluate(existingRuntime, existingModel, testCase.listA, testCase.listB);

            if (newResult != existingResult) {
                return String.format(
                        "Противоречие! На тесте: listA=%s, listB=%s. Новое правило вернуло: %b, а существующее: %b.",
                        testCase.listA, testCase.listB, newResult, existingResult
                );
            }
        }
        return null;
    }

    private boolean evaluate(DMNRuntime runtime, DMNModel model, List<String> listA, List<String> listB) {
        DMNContext context = runtime.newContext();
        context.set("listA", listA);
        context.set("listB", listB);
        DMNResult result = runtime.evaluateAll(model, context);

        if (result.hasErrors()) {
            return false;
        }
        Boolean checkResult = (Boolean) result.getContext().get("CheckIntersection");
        return checkResult != null && checkResult;
    }

    private record TestCase(List<String> listA, List<String> listB) {}
}

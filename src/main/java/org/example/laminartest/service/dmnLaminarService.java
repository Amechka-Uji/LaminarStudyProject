package org.example.laminartest.service;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieRuntimeFactory;
import org.kie.dmn.api.core.DMNContext;
import org.kie.dmn.api.core.DMNModel;
import org.kie.dmn.api.core.DMNResult;
import org.kie.dmn.api.core.DMNRuntime;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class dmnLaminarService {

    private final DMNRuntime dmnRuntime;
    private final DMNModel dmnModel;

    public dmnLaminarService() {
        KieServices kieServices = KieServices.Factory.get();
        KieContainer kieContainer = kieServices.getKieClasspathContainer();

        this.dmnRuntime = KieRuntimeFactory.of(kieContainer.getKieBase()).get(DMNRuntime.class);

        String namespace = "https://example.com/laminar";
        String modelName = "LaminarCheck";

        this.dmnModel = dmnRuntime.getModel(namespace, modelName);

        if (this.dmnModel == null) {
            throw new IllegalStateException("DMN model not found! Check namespace and name.");
        }
    }

    public boolean cousaten(List<String> listA, List<String> listB) {
        DMNContext context = dmnRuntime.newContext();
        context.set("listA", listA);
        context.set("listB", listB);

        DMNResult result = dmnRuntime.evaluateAll(dmnModel, context);

        if (result.hasErrors()) {
            System.out.println("Errors DMN: " + result.getMessages());
            return false;
        }

        return (Boolean) result.getContext().get("CheckIntersection");
    }
}
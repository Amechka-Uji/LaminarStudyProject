package org.example.laminartest.service;

import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.builder.Results;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieRuntimeFactory;
import org.kie.dmn.api.core.DMNModel;
import org.kie.dmn.api.core.DMNRuntime;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class dynamicDmnCompiler {

    public record CompiledRule(DMNRuntime runtime, DMNModel model) {}

    public CompiledRule compileFromXml(String xmlContent, String namespace, String modelName) {
        try {
            KieServices kieServices = KieServices.Factory.get();
            KieFileSystem kieFileSystem = kieServices.newKieFileSystem();

            String fileName = "src/main/resources/dynamic/" + UUID.randomUUID() + ".dmn";
            kieFileSystem.write(fileName, kieServices.getResources().newByteArrayResource(xmlContent.getBytes(StandardCharsets.UTF_8)));

            KieBuilder kieBuilder = kieServices.newKieBuilder(kieFileSystem).buildAll();
            Results results = kieBuilder.getResults();

            if (results.hasMessages(Message.Level.ERROR)) {
                throw new RuntimeException("Ошибка компиляции DMN: " + results.getMessages());
            }

            KieContainer kieContainer = kieServices.newKieContainer(kieBuilder.getKieModule().getReleaseId());
            DMNRuntime dmnRuntime = KieRuntimeFactory.of(kieContainer.getKieBase()).get(DMNRuntime.class);

            DMNModel model = dmnRuntime.getModel(namespace, modelName);
            if (model == null) {
                throw new RuntimeException("Модель не найдена после компиляции. Проверьте namespace и modelName.");
            }

            return new CompiledRule(dmnRuntime, model);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось скомпилировать правило: " + e.getMessage(), e);
        }
    }
}
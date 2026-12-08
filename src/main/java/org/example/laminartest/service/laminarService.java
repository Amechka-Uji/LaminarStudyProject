package org.example.laminartest.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.laminartest.dataTransferObjects.batchSetCreateRequest;
import org.example.laminartest.dataTransferObjects.setCreateRequest;
import org.example.laminartest.dataTransferObjects.setDataTransferObjects;
import org.example.laminartest.entity.element;
import org.example.laminartest.entity.familySet;
import org.example.laminartest.exceptionHandler.laminarViolationException;
import org.example.laminartest.repository.elementRepository;
import org.example.laminartest.repository.familySetRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class laminarService {

    private final elementRepository elementRepository;
    private final familySetRepository setRepository;
    private final dmnLaminarService dmnLaminarService;

    @Transactional
    public familySet addSet(setCreateRequest request) {
        List<element> newElements = elementRepository.findAllById(request.getElementIds());
        if (newElements.size() != request.getElementIds().size()) {
            throw new RuntimeException("Некоторые элементы не найдены в базовом списке");
        }

        familySet newSet = new familySet();
        newSet.setName(request.getName());
        newSet.setElements(new HashSet<>(newElements));

        List<familySet> existingSets = setRepository.findAll();
        List<setDataTransferObjects> missingSetsToAdd = new ArrayList<>();
        List<String> newElementValues = newElements.stream().map(element::getValue).toList();

        for (familySet existingSet : existingSets) {
            List<String> existingElementValues = existingSet.getElements().stream().map(element::getValue).toList();
            boolean cousaten = dmnLaminarService.cousaten(newElementValues, existingElementValues);

            if (cousaten) {
                boolean isNewSubsetOfExisting = existingSet.getElements().containsAll(newSet.getElements());
                boolean isExistingSubsetOfNew = newSet.getElements().containsAll(existingSet.getElements());

                if (!isNewSubsetOfExisting && !isExistingSubsetOfNew) {
                    Set<element> cousatenSet = new HashSet<>(newSet.getElements());
                    cousatenSet.retainAll(existingSet.getElements());
                    setDataTransferObjects missingSet = new setDataTransferObjects(
                            null,
                            "Недостающее множество/пересечение",
                            cousatenSet.stream().map(element::getValue).toList(),
                            cousatenSet.stream().map(element::getId).toList()
                    );
                    missingSetsToAdd.add(missingSet);

                    throw new laminarViolationException("Нарушение ламинарности", existingSet.getId(), missingSetsToAdd);

                }
            }
        }
        return setRepository.save(newSet);
    }

    @Transactional
    public void addSetsBatch(batchSetCreateRequest batchRequest) {
        List<familySet> newSets = new ArrayList<>();

        for (setCreateRequest req : batchRequest.getSets()) {
            List<element> elements = elementRepository.findAllById(req.getElementIds());
            if (elements.size() != req.getElementIds().size()) {
                throw new RuntimeException("Некоторые элементы не найдены в базовом списке");
            }
            familySet newSet = new familySet();
            newSet.setName(req.getName());
            newSet.setElements(new HashSet<>(elements));
            newSets.add(newSet);
        }

        List<familySet> allSets = new ArrayList<>(setRepository.findAll());
        allSets.addAll(newSets);

        for (int i = 0; i < allSets.size(); i++) {
            for (int j = i + 1; j < allSets.size(); j++) {
                familySet s1 = allSets.get(i);
                familySet s2 = allSets.get(j);

                List<String> listA = s1.getElements().stream().map(element::getValue).toList();
                List<String> listB = s2.getElements().stream().map(element::getValue).toList();

                if (dmnLaminarService.cousaten(listA, listB)) {
                    boolean s1InS2 = s2.getElements().containsAll(s1.getElements());
                    boolean s2InS1 = s1.getElements().containsAll(s2.getElements());

                    if (!s1InS2 && !s2InS1) {
                        Set<element> cousaten = new HashSet<>(s1.getElements());
                        cousaten.retainAll(s2.getElements());
                        List<setDataTransferObjects> missing = new ArrayList<>();
                        missing.add(new setDataTransferObjects(
                                null,
                                "Пересечение",
                                cousaten.stream().map(element::getValue).toList(),
                                cousaten.stream().map(element::getId).toList()
                        ));
                        throw new laminarViolationException("Нарушение ламинарности при пакетном добавлении", s1.getId(), missing);
                    }
                }
            }
        }
        setRepository.saveAll(newSets);
    }

    @Transactional
    public void deleteElement(Long elementId) {
        element el = elementRepository.findById(elementId)
                .orElseThrow(() -> new RuntimeException("Элемент не найден"));

        List<familySet> allSets = setRepository.findAll();

        java.util.Map<Long, Boolean> wasEqualBefore = new HashMap<>();
        for (int i = 0; i < allSets.size(); i++) {
            for (int j = i + 1; j < allSets.size(); j++) {
                boolean areEqual = allSets.get(i).getElements().equals(allSets.get(j).getElements());
                wasEqualBefore.put(allSets.get(i).getId() * 1000 + allSets.get(j).getId(), areEqual);
            }
        }

        List<familySet> setsToUpdate = new ArrayList<>();
        for (familySet s : allSets) {
            if (s.getElements().contains(el)) {
                s.getElements().remove(el);
                setsToUpdate.add(s);
            }
        }

        for (int i = 0; i < allSets.size(); i++) {
            for (int j = i + 1; j < allSets.size(); j++) {
                boolean isEqualNow = allSets.get(i).getElements().equals(allSets.get(j).getElements());
                boolean wasEqual = wasEqualBefore.getOrDefault(allSets.get(i).getId() * 1000 + allSets.get(j).getId(), false);

                if (isEqualNow && !wasEqual) {
                    throw new RuntimeException("Удаление элемента нарушает ламинарность: множества "
                            + allSets.get(i).getId() + " и " + allSets.get(j).getId() + " станут идентичными!");
                }
            }
        }

        setRepository.saveAll(setsToUpdate);
        elementRepository.delete(el);
    }
}
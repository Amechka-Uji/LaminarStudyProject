package org.example.laminartest.Controller;

import lombok.RequiredArgsConstructor;
import org.example.laminartest.entity.SegmentSet;
import org.example.laminartest.entity.element;
import org.example.laminartest.entity.familySet;
import org.example.laminartest.repository.SegmentSetRepository;
import org.example.laminartest.repository.elementRepository;
import org.example.laminartest.repository.familySetRepository;
import org.example.laminartest.service.laminarService;
import org.example.laminartest.dataTransferObjects.batchSetCreateRequest;
import org.example.laminartest.dataTransferObjects.setCreateRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class laminarController {

    private final laminarService laminarService;
    private final elementRepository elementRepository;
    private final familySetRepository setRepository;
    private final SegmentSetRepository segmentSetRepository;

    @PostMapping("/elements")
    public element addElement(@RequestBody element el) {
        return elementRepository.save(el);
    }

    @GetMapping("/elements")
    public List<element> getAllElements() {
        return elementRepository.findAll();
    }

    @DeleteMapping("/elements/{id}")
    public ResponseEntity<?> deleteElement(@PathVariable Long id) {
        laminarService.deleteElement(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/sets")
    public List<familySet> getAllSets() {
        return setRepository.findAll();
    }

    @PostMapping("/sets")
    public ResponseEntity<?> addSet(@RequestBody setCreateRequest request) {
        return ResponseEntity.ok(laminarService.addSet(request));
    }

    @PostMapping("/sets/batch")
    public ResponseEntity<?> addSetsBatch(@RequestBody batchSetCreateRequest request) {
        laminarService.addSetsBatch(request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/sets/{id}")
    public ResponseEntity<?> deleteSet(@PathVariable Long id) {
        setRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/segmentsets")
    public List<SegmentSet> getAllSegmentSets() {
        return segmentSetRepository.findAll();
    }

    @PostMapping("/segmentsets")
    public SegmentSet createSegmentSet(@RequestBody SegmentSet segmentSet) {
        return segmentSetRepository.save(segmentSet);
    }
}
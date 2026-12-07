package com.faultrc.controller;

import com.faultrc.common.ResponseData;
import com.faultrc.dto.SymptomCreateRequest;
import com.faultrc.entity.Symptom;
import com.faultrc.service.SymptomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/faults/{faultId}/symptoms")
public class SymptomController {

    private final SymptomService symptomService;

    public SymptomController(SymptomService symptomService) {
        this.symptomService = symptomService;
    }

    @PostMapping
    public ResponseEntity<ResponseData<Symptom>> create(@PathVariable String faultId,
                                                         @Valid @RequestBody SymptomCreateRequest req) {
        Symptom created = symptomService.createSymptom(faultId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseData.ok(created));
    }

    @GetMapping
    public ResponseData<List<Symptom>> list(@PathVariable String faultId) {
        return ResponseData.ok(symptomService.listSymptoms(faultId));
    }
}

package com.faultrc.controller;

import com.faultrc.common.ResponseData;
import com.faultrc.dto.EvidenceCreateRequest;
import com.faultrc.entity.Evidence;
import com.faultrc.service.EvidenceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/faults/{faultId}/evidences")
public class EvidenceController {

    private final EvidenceService evidenceService;

    public EvidenceController(EvidenceService evidenceService) {
        this.evidenceService = evidenceService;
    }

    @PostMapping
    public ResponseEntity<ResponseData<Evidence>> create(@PathVariable String faultId,
                                                         @Valid @RequestBody EvidenceCreateRequest req) {
        Evidence created = evidenceService.createEvidence(faultId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseData.ok(created));
    }

    @GetMapping
    public ResponseData<List<Evidence>> list(@PathVariable String faultId) {
        return ResponseData.ok(evidenceService.listEvidences(faultId));
    }
}

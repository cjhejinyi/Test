package com.faultrc.controller;

import com.faultrc.common.ResponseData;
import com.faultrc.dto.ResolutionCreateRequest;
import com.faultrc.entity.Resolution;
import com.faultrc.service.ResolutionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/faults/{faultId}/resolutions")
public class ResolutionController {

    private final ResolutionService resolutionService;

    public ResolutionController(ResolutionService resolutionService) {
        this.resolutionService = resolutionService;
    }

    @PostMapping
    public ResponseEntity<ResponseData<Resolution>> create(@PathVariable String faultId,
                                                             @Valid @RequestBody ResolutionCreateRequest req) {
        Resolution created = resolutionService.createResolution(faultId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseData.ok(created));
    }

    @GetMapping
    public ResponseData<List<Resolution>> list(@PathVariable String faultId) {
        return ResponseData.ok(resolutionService.listResolutions(faultId));
    }
}

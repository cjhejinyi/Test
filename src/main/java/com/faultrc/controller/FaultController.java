package com.faultrc.controller;

import com.faultrc.common.PageData;
import com.faultrc.common.ResponseData;
import com.faultrc.dto.FaultCreateRequest;
import com.faultrc.dto.FaultDetailResponse;
import com.faultrc.dto.FaultUpdateRequest;
import com.faultrc.entity.Fault;
import com.faultrc.service.FaultService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/faults")
public class FaultController {

    private final FaultService faultService;

    public FaultController(FaultService faultService) {
        this.faultService = faultService;
    }

    @PostMapping
    public ResponseEntity<ResponseData<Fault>> create(@Valid @RequestBody FaultCreateRequest req) {
        Fault created = faultService.createFault(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseData.ok(created));
    }

    @GetMapping
    public ResponseData<PageData<Fault>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String keyword) {
        PageData<Fault> data = faultService.listFaults(page, pageSize, status, severity, source, keyword);
        return ResponseData.ok(data);
    }

    @GetMapping("/{id}")
    public ResponseData<FaultDetailResponse> detail(@PathVariable String id) {
        return ResponseData.ok(faultService.getFaultDetail(id));
    }

    @PatchMapping("/{id}")
    public ResponseData<Fault> update(@PathVariable String id, @Valid @RequestBody FaultUpdateRequest req) {
        return ResponseData.ok(faultService.updateFault(id, req));
    }
}

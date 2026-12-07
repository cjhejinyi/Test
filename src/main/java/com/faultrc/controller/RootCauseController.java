package com.faultrc.controller;

import com.faultrc.common.ResponseData;
import com.faultrc.dto.DiagnoseRequest;
import com.faultrc.entity.RootCause;
import com.faultrc.service.RootCauseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/faults/{faultId}")
public class RootCauseController {

    private final RootCauseService rootCauseService;

    public RootCauseController(RootCauseService rootCauseService) {
        this.rootCauseService = rootCauseService;
    }

    @PostMapping("/diagnose")
    public ResponseEntity<ResponseData<List<RootCause>>> diagnose(@PathVariable String faultId,
                                                                   @Valid @RequestBody DiagnoseRequest req) {
        List<RootCause> rootCauses = rootCauseService.diagnose(faultId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseData.ok(rootCauses));
    }

    @GetMapping("/rootcauses")
    public ResponseData<List<RootCause>> list(@PathVariable String faultId) {
        return ResponseData.ok(rootCauseService.listRootCauses(faultId));
    }
}

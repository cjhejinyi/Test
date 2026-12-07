package com.faultrc.dto;

import com.faultrc.entity.Evidence;
import com.faultrc.entity.Fault;
import com.faultrc.entity.Resolution;
import com.faultrc.entity.RootCause;
import com.faultrc.entity.Symptom;
import com.faultrc.entity.TimelineEvent;
import lombok.Data;

import java.util.List;

@Data
public class FaultDetailResponse {
    private Fault fault;
    private List<Symptom> symptoms;
    private List<Evidence> evidences;
    private List<RootCause> rootCauses;
    private List<TimelineEvent> timeline;
    private List<Resolution> resolutions;
}

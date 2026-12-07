package com.faultrc.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponseData<T> {
    private T data;
    private String requestId;

    public static <T> ResponseData<T> ok(T data) {
        return new ResponseData<>(data, java.util.UUID.randomUUID().toString());
    }
}

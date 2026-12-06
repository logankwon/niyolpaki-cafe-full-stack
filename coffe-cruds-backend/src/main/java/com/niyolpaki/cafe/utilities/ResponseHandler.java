package com.niyolpaki.cafe.utilities;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class ResponseHandler {

    public <T> ResponseEntity<ApiEnvelope<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ApiEnvelope<>(message, 200, data));
    }

    public <T> ResponseEntity<ApiEnvelope<T>> ok(T data) {
        return ok("OK", data);
    }
}

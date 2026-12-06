package com.niyolpaki.cafe.utilities;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.net.URI;

public final class ApiProblems {

    public static final String CODE = "code";
    public static final String TRACE_ID = "traceId";

    private ApiProblems() {
    }

    public static ProblemDetail of(HttpStatus status, String code, String detail, String path) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title(status));
        problem.setType(URI.create("about:blank"));
        problem.setInstance(URI.create(path == null || path.isBlank() ? "/" : path));
        problem.setProperty(CODE, code);
        problem.setProperty(TRACE_ID, currentTraceId());
        return problem;
    }

    public static String currentTraceId() {
        String traceId = MDC.get(TraceIds.MDC_KEY);
        return traceId == null ? "" : traceId;
    }

    private static String title(HttpStatus status) {
        return switch (status) {
            case BAD_REQUEST -> "Solicitud inválida";
            case UNAUTHORIZED -> "No autenticado";
            case FORBIDDEN -> "Acceso denegado";
            case CONFLICT -> "Conflicto";
            default -> "Error interno";
        };
    }
}

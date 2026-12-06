package com.niyolpaki.cafe.utilities;

public record ApiEnvelope<T>(String message, int status, T data) {
}

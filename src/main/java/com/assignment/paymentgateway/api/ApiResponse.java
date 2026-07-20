package com.assignment.paymentgateway.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private boolean success;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    private T data;

    private ApiError error;

}
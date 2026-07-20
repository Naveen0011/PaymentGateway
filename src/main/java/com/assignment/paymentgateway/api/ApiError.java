package com.assignment.paymentgateway.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ApiError {

    private String code;

    private String message;

    private Map<String,String> validationErrors;

}
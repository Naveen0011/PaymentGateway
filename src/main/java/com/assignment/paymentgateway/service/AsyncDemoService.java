package com.assignment.paymentgateway.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AsyncDemoService {

    @Async("paymentExecutor")
    public void test() {
        log.info("Running on {}", Thread.currentThread().getName());
    }
}

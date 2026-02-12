package com.sugarfit.template.controller;

import java.util.UUID;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sugarfit.template.service.ExampleService;
import com.sugarfit.template.dto.ExampleRequest;
import com.sugarfit.template.dto.ExampleResponse;
import org.slf4j.MDC;


@RestController
@RequestMapping("/example")
@RequiredArgsConstructor
public class ExampleController {

    private final ExampleService exampleService;

    @PostMapping
    public ResponseEntity<ExampleResponse> process(
            @Valid @RequestBody ExampleRequest request) {

        String requestId = MDC.get("requestId");

        exampleService.process(request);

        return ResponseEntity.ok(
                new ExampleResponse("SUCCESS", requestId)
        );
    }
}

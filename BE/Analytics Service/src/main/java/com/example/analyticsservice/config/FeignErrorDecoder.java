package com.example.analyticsservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

@Slf4j
public class FeignErrorDecoder implements ErrorDecoder {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Exception decode(String methodKey, Response response) {
        String message = "Request failed";
        
        if (response.body() != null) {
            try (InputStream body = response.body().asInputStream()) {
                Map<String, Object> errorResponse = objectMapper.readValue(body, Map.class);
                message = (String) errorResponse.getOrDefault("message", message);
            } catch (IOException e) {
                log.error("Failed to process response body", e);
            }
        }
        
        return new ResponseStatusException(
            HttpStatus.valueOf(response.status()),
            String.format("%s: %s", message, response.reason())
        );
    }
}

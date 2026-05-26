package com.btvn.ss10ex2.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiDataResponse <T>{
    private boolean success;
    private String message;
    private T data;
    private Object error;
    private HttpStatus httpStatus;
}

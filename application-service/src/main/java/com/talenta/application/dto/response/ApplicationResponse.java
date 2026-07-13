package com.talenta.application.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationResponse<T> {

    private T data;
    private List<ErrorResponse> errors;

    public ApplicationResponse(T data) {
        this.data = data;
    }

    public ApplicationResponse(List<ErrorResponse> errors) {
        this.errors = errors;
    }
}

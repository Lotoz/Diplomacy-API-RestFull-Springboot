package com.diplomacy_for_dukes.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(name = "ErrorDto", description = "Represents the structure of an error response")
public class ErrorDto {

    @Schema(description = "Error message describing what went wrong", example = "Resource not found")
    private String message;

    @Schema(description = "Application-specific error code", example = "501")
    private String code;
}

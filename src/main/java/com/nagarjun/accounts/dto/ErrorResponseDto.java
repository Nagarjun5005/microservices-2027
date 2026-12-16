package com.nagarjun.accounts.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Schema(
        name = "ErrorResponse",
        description = "Details of a failed request"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponseDto {

    @Schema(description = "API path the client called", example = "uri=/api/fetch")
    private String apiPath;

    @Schema(description = "HTTP status of the error", example = "404 NOT_FOUND")
    private HttpStatus errorCode;

    @Schema(description = "What went wrong",
            example = "Customer not found with the given input data mobileNumber : '9876543210'")
    private String errorMessage;

    @Schema(description = "When the error happened", example = "2026-12-16T10:15:30")
    private LocalDateTime errorTime;
}

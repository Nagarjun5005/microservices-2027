package com.nagarjun.accounts.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(
        name = "Account",
        description = "Bank account details of a customer"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountDto {

    @Schema(description = "10-digit account number, generated when the account is created", example = "6390376418")
    @NotNull(message = "Account number can not be empty")
    @Min(value = 1_000_000_000L, message = "Account number must be 10 digits")
    @Max(value = 9_999_999_999L, message = "Account number must be 10 digits")
    private Long accountNumber;

    @Schema(description = "Type of the account", example = "Savings")
    @NotEmpty(message = "Account type can not be empty")
    private String accountType;

    @Schema(description = "Address of the branch that holds the account", example = "123 Main Street, New York")
    @NotEmpty(message = "Branch address can not be empty")
    @Size(max = 200, message = "Branch address must be at most 200 characters")
    private String branchAddress;
}

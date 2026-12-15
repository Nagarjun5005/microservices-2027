package com.nagarjun.accounts.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountDto {

    @NotNull(message = "Account number can not be empty")
    @Min(value = 1_000_000_000L, message = "Account number must be 10 digits")
    @Max(value = 9_999_999_999L, message = "Account number must be 10 digits")
    private Long accountNumber;

    @NotEmpty(message = "Account type can not be empty")
    private String accountType;

    @NotEmpty(message = "Branch address can not be empty")
    @Size(max = 200, message = "Branch address must be at most 200 characters")
    private String branchAddress;
}

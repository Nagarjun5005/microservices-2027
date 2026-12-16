package com.nagarjun.accounts.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(
        name = "Customer",
        description = "Customer details, with their account details when fetching or updating"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {

    @Schema(description = "Full name of the customer", example = "Nagarjun Kumar")
    @NotEmpty(message = "Name can not be empty")
    @Size(min = 5, max = 100, message = "Name must be between 5 and 100 characters")
    private String name;

    @Schema(description = "Email address of the customer", example = "customer@example.com")
    @NotEmpty(message = "Email can not be empty")
    @Email(message = "Email must be a valid address")
    private String email;

    @Schema(description = "10-digit mobile number of the customer", example = "9876543210")
    @NotEmpty(message = "Mobile number can not be empty")
    @Pattern(regexp = "^\\d{10}$", message = "Mobile number must be 10 digits")
    private String mobileNumber;

    /** Not needed on create; validated only when present (update sends it). */
    @Schema(description = "Account details of the customer: leave out on create, required on update")
    @Valid
    private AccountDto accountDto;
}

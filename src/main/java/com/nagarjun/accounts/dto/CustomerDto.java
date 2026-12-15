package com.nagarjun.accounts.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {

    @NotEmpty(message = "Name can not be empty")
    @Size(min = 5, max = 100, message = "Name must be between 5 and 100 characters")
    private String name;

    @NotEmpty(message = "Email can not be empty")
    @Email(message = "Email must be a valid address")
    private String email;

    @NotEmpty(message = "Mobile number can not be empty")
    @Pattern(regexp = "^\\d{10}$", message = "Mobile number must be 10 digits")
    private String mobileNumber;

    /** Not needed on create; validated only when present (update sends it). */
    @Valid
    private AccountDto accountDto;
}

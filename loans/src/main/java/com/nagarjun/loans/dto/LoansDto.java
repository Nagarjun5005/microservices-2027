package com.nagarjun.loans.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(
        name = "Loans",
        description = "Loan details of a customer"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoansDto {

    @Schema(description = "10-digit mobile number of the customer", example = "9876543210")
    @NotEmpty(message = "Mobile number can not be empty")
    @Pattern(regexp = "^\\d{10}$", message = "Mobile number must be 10 digits")
    private String mobileNumber;

    @Schema(description = "12-digit loan number, generated when the loan is issued", example = "548732457654")
    @NotEmpty(message = "Loan number can not be empty")
    @Pattern(regexp = "^\\d{12}$", message = "Loan number must be 12 digits")
    private String loanNumber;

    @Schema(description = "Type of the loan", example = "Home Loan")
    @NotEmpty(message = "Loan type can not be empty")
    private String loanType;

    @Schema(description = "Total amount of the loan", example = "100000")
    @NotNull(message = "Total loan can not be empty")
    @Positive(message = "Total loan must be greater than zero")
    private Integer totalLoan;

    @Schema(description = "Amount repaid so far", example = "1000")
    @NotNull(message = "Amount paid can not be empty")
    @PositiveOrZero(message = "Amount paid must be zero or more")
    private Integer amountPaid;

    @Schema(description = "Amount still owed: total loan minus amount paid", example = "99000")
    @NotNull(message = "Outstanding amount can not be empty")
    @PositiveOrZero(message = "Outstanding amount must be zero or more")
    private Integer outstandingAmount;
}

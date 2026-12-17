package com.nagarjun.cards.dto;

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
        name = "Cards",
        description = "Card details of a customer"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardsDto {

    @Schema(description = "10-digit mobile number of the customer", example = "9876543210")
    @NotEmpty(message = "Mobile number can not be empty")
    @Pattern(regexp = "^\\d{10}$", message = "Mobile number must be 10 digits")
    private String mobileNumber;

    @Schema(description = "12-digit card number, generated when the card is issued", example = "100646930341")
    @NotEmpty(message = "Card number can not be empty")
    @Pattern(regexp = "^\\d{12}$", message = "Card number must be 12 digits")
    private String cardNumber;

    @Schema(description = "Type of the card", example = "Credit Card")
    @NotEmpty(message = "Card type can not be empty")
    private String cardType;

    @Schema(description = "Total amount the card can spend", example = "100000")
    @NotNull(message = "Total limit can not be empty")
    @Positive(message = "Total limit must be greater than zero")
    private Integer totalLimit;

    @Schema(description = "Amount spent so far", example = "1000")
    @NotNull(message = "Amount used can not be empty")
    @PositiveOrZero(message = "Amount used must be zero or more")
    private Integer amountUsed;

    @Schema(description = "Amount still available: total limit minus amount used", example = "99000")
    @NotNull(message = "Available amount can not be empty")
    @PositiveOrZero(message = "Available amount must be zero or more")
    private Integer availableAmount;
}

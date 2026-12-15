package com.nagarjun.accounts.service;

import com.nagarjun.accounts.dto.CustomerDto;

public interface AccountsService {

    /**
     * Creates a customer and an account for them.
     *
     * @param customerDto the customer's details
     */
    void createAccount(CustomerDto customerDto);

    /**
     * Fetches a customer and their account by mobile number.
     *
     * @param mobileNumber the customer's mobile number
     * @return the customer's details, with their account in {@code accountDto}
     */
    CustomerDto fetchAccount(String mobileNumber);
}

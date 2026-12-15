package com.nagarjun.accounts.service;

import com.nagarjun.accounts.dto.CustomerDto;

public interface AccountsService {

    /**
     * Creates a customer and an account for them.
     *
     * @param customerDto the customer's details
     */
    void createAccount(CustomerDto customerDto);
}

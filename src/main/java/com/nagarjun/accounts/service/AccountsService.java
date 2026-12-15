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

    /**
     * Updates a customer and their account. The account is found by
     * {@code accountDto.accountNumber}, and the customer through that account.
     *
     * @param customerDto the new details, including {@code accountDto}
     * @return true if the update was applied, false if no account details were sent
     */
    boolean updateAccount(CustomerDto customerDto);

    /**
     * Deletes a customer and their account.
     *
     * @param mobileNumber the customer's mobile number
     * @return true once both are deleted
     */
    boolean deleteAccount(String mobileNumber);
}

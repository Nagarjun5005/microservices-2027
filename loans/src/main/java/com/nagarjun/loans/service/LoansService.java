package com.nagarjun.loans.service;

import com.nagarjun.loans.dto.LoansDto;

public interface LoansService {

    /**
     * Issues a new home loan for the customer.
     *
     * @param mobileNumber the customer's mobile number
     */
    void createLoan(String mobileNumber);

    /**
     * Fetches the customer's loan by mobile number.
     *
     * @param mobileNumber the customer's mobile number
     * @return the loan's details
     */
    LoansDto fetchLoan(String mobileNumber);

    /**
     * Updates a loan. The loan is found by {@code loansDto.loanNumber}.
     *
     * @param loansDto the new loan details
     * @return true if the update was applied
     */
    boolean updateLoan(LoansDto loansDto);

    /**
     * Deletes the customer's loan.
     *
     * @param mobileNumber the customer's mobile number
     * @return true once the loan is deleted
     */
    boolean deleteLoan(String mobileNumber);
}

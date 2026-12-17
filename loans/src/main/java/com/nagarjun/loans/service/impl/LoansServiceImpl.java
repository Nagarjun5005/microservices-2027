package com.nagarjun.loans.service.impl;

import com.nagarjun.loans.constants.LoansConstants;
import com.nagarjun.loans.dto.LoansDto;
import com.nagarjun.loans.entity.Loans;
import com.nagarjun.loans.exception.LoanAlreadyExistsException;
import com.nagarjun.loans.exception.ResourceNotFoundException;
import com.nagarjun.loans.mapper.LoansMapper;
import com.nagarjun.loans.repository.LoansRepository;
import com.nagarjun.loans.service.LoansService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

@Service
@AllArgsConstructor
public class LoansServiceImpl implements LoansService {

    private final LoansRepository loansRepository;

    /** One loan per mobile number: refuses if the customer already has one. */
    @Override
    @Transactional
    public void createLoan(String mobileNumber) {
        loansRepository.findByMobileNumber(mobileNumber)
                .ifPresent(existing -> {
                    throw new LoanAlreadyExistsException(
                            "Loan already registered with the given mobile number " + mobileNumber);
                });
        loansRepository.save(createNewLoan(mobileNumber));
    }

    @Override
    public LoansDto fetchLoan(String mobileNumber) {
        Loans loans = loansRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "mobileNumber", mobileNumber));
        return LoansMapper.mapToLoansDto(loans, new LoansDto());
    }

    /**
     * Loan number is the key and never changes. Outstanding amount is recomputed
     * from the total loan and the amount paid, so the two can't disagree.
     */
    @Override
    @Transactional
    public boolean updateLoan(LoansDto loansDto) {
        Loans loans = loansRepository.findByLoanNumber(loansDto.getLoanNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "loanNumber", loansDto.getLoanNumber()));

        // A new mobile number must not already have another loan
        loansRepository.findByMobileNumber(loansDto.getMobileNumber())
                .filter(other -> !other.getLoanId().equals(loans.getLoanId()))
                .ifPresent(other -> {
                    throw new LoanAlreadyExistsException(
                            "Loan already registered with the given mobile number " + loansDto.getMobileNumber());
                });

        if (loansDto.getAmountPaid() > loansDto.getTotalLoan()) {
            return false;
        }

        LoansMapper.mapToLoans(loansDto, loans);
        loans.setOutstandingAmount(loans.getTotalLoan() - loans.getAmountPaid());
        loansRepository.save(loans);
        return true;
    }

    @Override
    @Transactional
    public boolean deleteLoan(String mobileNumber) {
        Loans loans = loansRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "mobileNumber", mobileNumber));
        loansRepository.deleteById(loans.getLoanId());
        return true;
    }

    /** A home loan of the default amount, nothing paid yet, and a random unused 12-digit number. */
    private Loans createNewLoan(String mobileNumber) {
        Loans newLoan = new Loans();
        newLoan.setMobileNumber(mobileNumber);
        newLoan.setLoanNumber(generateLoanNumber());
        newLoan.setLoanType(LoansConstants.HOME_LOAN);
        newLoan.setTotalLoan(LoansConstants.NEW_LOAN_LIMIT);
        newLoan.setAmountPaid(0);
        newLoan.setOutstandingAmount(LoansConstants.NEW_LOAN_LIMIT);
        return newLoan;
    }

    /** Random number from 100000000000 to 999999999999, retried until unused. */
    private String generateLoanNumber() {
        String loanNumber;
        do {
            loanNumber = Long.toString(
                    ThreadLocalRandom.current().nextLong(100_000_000_000L, 1_000_000_000_000L));
        } while (loansRepository.existsByLoanNumber(loanNumber));
        return loanNumber;
    }
}

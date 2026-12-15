package com.nagarjun.accounts.service.impl;

import com.nagarjun.accounts.constants.AccountsConstants;
import com.nagarjun.accounts.dto.AccountDto;
import com.nagarjun.accounts.dto.CustomerDto;
import com.nagarjun.accounts.entity.Accounts;
import com.nagarjun.accounts.entity.Customer;
import com.nagarjun.accounts.exception.CustomerAlreadyExistsException;
import com.nagarjun.accounts.exception.ResourceNotFoundException;
import com.nagarjun.accounts.mapper.AccountsMapper;
import com.nagarjun.accounts.mapper.CustomerMapper;
import com.nagarjun.accounts.repository.AccountsRepository;
import com.nagarjun.accounts.repository.CustomerRepository;
import com.nagarjun.accounts.service.AccountsService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@AllArgsConstructor
public class AccountsServiceImpl implements AccountsService {

    private static final String SYSTEM_USER = "Anonymous";

    private final AccountsRepository accountsRepository;
    private final CustomerRepository customerRepository;

    /**
     * Saves the customer, then opens a savings account for them.
     * Both inserts run in one transaction: if the account fails, the customer is rolled back too.
     */
    @Override
    @Transactional
    public void createAccount(CustomerDto customerDto) {
        customerRepository.findByMobileNumber(customerDto.getMobileNumber())
                .ifPresent(existing -> {
                    throw new CustomerAlreadyExistsException(
                            "Customer already registered with the given mobile number "
                                    + customerDto.getMobileNumber());
                });

        Customer customer = CustomerMapper.mapToCustomer(customerDto, new Customer());
        customer.setCreatedAt(LocalDateTime.now());
        customer.setCreatedBy(SYSTEM_USER);
        Customer savedCustomer = customerRepository.save(customer);

        accountsRepository.save(createNewAccount(savedCustomer));
    }

    @Override
    public CustomerDto fetchAccount(String mobileNumber) {

        //if there is no account throw resource not found exception
        Customer customerFound = customerRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber));

        //i need to find the account details
        Accounts accounts = accountsRepository.findByCustomerId(customerFound.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", "customerId",
                        customerFound.getCustomerId().toString()));

        CustomerDto customerDto = CustomerMapper.mapToCustomerDto(customerFound, new CustomerDto());
        AccountDto accountDto = AccountsMapper.mapToAccountDto(accounts, new AccountDto());
        customerDto.setAccountDto(accountDto);
        return customerDto;

    }

    /**
     * Builds a savings account for the customer at the default branch,
     * with a random 10-digit account number.
     */
    private Accounts createNewAccount(Customer customer) {
        Accounts newAccount = new Accounts();
        newAccount.setCustomerId(customer.getCustomerId());
        newAccount.setAccountNumber(generateAccountNumber());
        newAccount.setAccountType(AccountsConstants.SAVINGS);
        newAccount.setBranchAddress(AccountsConstants.ADDRESS);
        newAccount.setCreatedAt(LocalDateTime.now());
        newAccount.setCreatedBy(SYSTEM_USER);
        return newAccount;
    }

    /** Random number from 1000000000 to 9999999999, retried until unused. */
    private long generateAccountNumber() {
        long accountNumber;
        do {
            accountNumber = ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
        } while (accountsRepository.existsById(accountNumber));
        return accountNumber;
    }
}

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
     * Account number is the key: it finds the account, and the account's customerId finds the customer.
     * The account number and customerId themselves never change.
     */
    @Override
    @Transactional
    public boolean updateAccount(CustomerDto customerDto) {
        AccountDto accountDto = customerDto.getAccountDto();
        if (accountDto == null || accountDto.getAccountNumber() == null) {
            return false;
        }

        Accounts accounts = accountsRepository.findById(accountDto.getAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Account", "accountNumber",
                        accountDto.getAccountNumber().toString()));
        AccountsMapper.mapToAccounts(accountDto, accounts);
        accounts.setUpdatedAt(LocalDateTime.now());
        accounts.setUpdatedBy(SYSTEM_USER);
        accountsRepository.save(accounts);

        Long customerId = accounts.getCustomerId();
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "customerId", customerId.toString()));

        // A new mobile number must not already belong to another customer
        customerRepository.findByMobileNumber(customerDto.getMobileNumber())
                .filter(other -> !other.getCustomerId().equals(customerId))
                .ifPresent(other -> {
                    throw new CustomerAlreadyExistsException(
                            "Customer already registered with the given mobile number "
                                    + customerDto.getMobileNumber());
                });

        CustomerMapper.mapToCustomer(customerDto, customer);
        customer.setUpdatedAt(LocalDateTime.now());
        customer.setUpdatedBy(SYSTEM_USER);
        customerRepository.save(customer);
        return true;
    }

    /** Deletes the account first, then the customer, in one transaction. */
    @Override
    @Transactional
    public boolean deleteAccount(String mobileNumber) {
        Customer customer = customerRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber));

        accountsRepository.deleteByCustomerId(customer.getCustomerId());
        customerRepository.deleteById(customer.getCustomerId());
        return true;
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

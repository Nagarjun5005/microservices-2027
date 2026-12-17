package com.nagarjun.accounts.mapper;

import com.nagarjun.accounts.dto.AccountDto;
import com.nagarjun.accounts.entity.Accounts;

public final class AccountsMapper {

    private AccountsMapper() {
        // static helpers only
    }

    public static AccountDto mapToAccountDto(Accounts accounts, AccountDto accountDto) {
        accountDto.setAccountNumber(accounts.getAccountNumber());
        accountDto.setAccountType(accounts.getAccountType());
        accountDto.setBranchAddress(accounts.getBranchAddress());
        return accountDto;
    }

    public static Accounts mapToAccounts(AccountDto accountDto, Accounts accounts) {
        accounts.setAccountNumber(accountDto.getAccountNumber());
        accounts.setAccountType(accountDto.getAccountType());
        accounts.setBranchAddress(accountDto.getBranchAddress());
        return accounts;
    }
}

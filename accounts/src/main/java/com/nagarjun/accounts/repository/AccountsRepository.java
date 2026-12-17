package com.nagarjun.accounts.repository;

import com.nagarjun.accounts.entity.Accounts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface AccountsRepository extends JpaRepository<Accounts, Long> {


    Optional<Accounts>findByCustomerId(Long customerid);

    /** Must run inside a transaction: the service method calling it is @Transactional. */
    void deleteByCustomerId(Long customerId);

}

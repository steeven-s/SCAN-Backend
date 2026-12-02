
package com.carrental.repository;

import com.carrental.entity.AccountTransaction;
import com.carrental.entity.TransactionType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AccountTransactionRepository
        extends JpaRepository<AccountTransaction, Long>,
                JpaSpecificationExecutor<AccountTransaction> {

    Page<AccountTransaction> findAllByOrderByTransactionDateDescIdDesc(
            Pageable pageable
    );

    Page<AccountTransaction> findByTransactionTypeOrderByTransactionDateDescIdDesc(
            TransactionType transactionType,
            Pageable pageable
    );
}

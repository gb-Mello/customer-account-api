package com.gabrielmello.customer_account_api.repository;

import com.gabrielmello.customer_account_api.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, Long> {

    boolean existsByDocumentNumber(String documentNumber);
}
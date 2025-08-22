package com.example.finance.Manager.repository;

import com.example.finance.Manager.model.Transaction;
import com.example.finance.Manager.model.Transaction.Type;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUser_IdOrderByDateDesc(Long userId);

    List<Transaction> findByUser_IdAndDateBetweenOrderByDateDesc(Long userId, LocalDate start, LocalDate end);

    @Query("select coalesce(sum(t.amount),0) from Transaction t where t.user.id = :userId and t.type = :type and t.date between :start and :end")
    BigDecimal sumAmountByTypeInPeriod(Long userId, Type type, LocalDate start, LocalDate end);

    @Query("select t.category, coalesce(sum(t.amount),0) from Transaction t where t.user.id = :userId and t.type = :type and t.date between :start and :end group by t.category")
    List<Object[]> sumByCategoryInPeriod(Long userId, Type type, LocalDate start, LocalDate end);
}

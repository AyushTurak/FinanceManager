package com.example.finance.Manager.service;

import com.example.finance.Manager.dto.MonthlySummaryResponse;
import com.example.finance.Manager.dto.TransactionRequest;
import com.example.finance.Manager.dto.TransactionResponse;
import com.example.finance.Manager.model.Transaction;
import com.example.finance.Manager.model.User;
import com.example.finance.Manager.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;
import java.math.BigDecimal;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public TransactionResponse create(User user, TransactionRequest req) {
        Transaction t = new Transaction();
        t.setUser(user);
        t.setType(Transaction.Type.valueOf(req.getType().toUpperCase()));
        t.setAmount(req.getAmount());
        t.setCategory(req.getCategory());
        t.setDate(LocalDate.parse(req.getDate()));
        t.setDescription(req.getDescription());
        Transaction saved = transactionRepository.save(t);
        return toResponse(saved);
    }

    public List<TransactionResponse> listAll(User user) {
        return transactionRepository.findByUser_IdOrderByDateDesc(user.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<TransactionResponse> listByMonth(User user, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        return transactionRepository
                .findByUser_IdAndDateBetweenOrderByDateDesc(user.getId(), start, end)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public TransactionResponse update(User user, Long id, TransactionRequest req) {
        Transaction t = ensureOwned(user, id);
        t.setType(Transaction.Type.valueOf(req.getType().toUpperCase()));
        t.setAmount(req.getAmount());
        t.setCategory(req.getCategory());
        t.setDate(LocalDate.parse(req.getDate()));
        t.setDescription(req.getDescription());
        return toResponse(transactionRepository.save(t));
    }

    public void delete(User user, Long id) {
        Transaction t = ensureOwned(user, id);
        transactionRepository.delete(t);
    }

    public MonthlySummaryResponse monthlySummary(User user, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        BigDecimal income = transactionRepository.sumAmountByTypeInPeriod(user.getId(), Transaction.Type.INCOME, start, end);
        BigDecimal expense = transactionRepository.sumAmountByTypeInPeriod(user.getId(), Transaction.Type.EXPENSE, start, end);
        BigDecimal net = income.subtract(expense);

        Map<String, BigDecimal> expByCat = listToMap(transactionRepository.sumByCategoryInPeriod(user.getId(), Transaction.Type.EXPENSE, start, end));
        Map<String, BigDecimal> incByCat = listToMap(transactionRepository.sumByCategoryInPeriod(user.getId(), Transaction.Type.INCOME, start, end));

        return new MonthlySummaryResponse(year, month, income, expense, net, expByCat, incByCat);
    }

    private Map<String, BigDecimal> listToMap(List<Object[]> rows) {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (Object[] r : rows) {
            map.put((String) r[0], (BigDecimal) r[1]);
        }
        return map;
    }

    private Transaction ensureOwned(User user, Long id) {
        Transaction t = transactionRepository.findById(id).orElseThrow(() -> new RuntimeException("Transaction not found"));
        if (!t.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Forbidden: not your transaction");
        }
        return t;
    }

    private TransactionResponse toResponse(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getType().name(),
                t.getAmount(),
                t.getCategory(),
                t.getDate().toString(),
                t.getDescription()
        );
    }
}

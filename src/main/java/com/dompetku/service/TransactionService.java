package com.dompetku.service;

import com.dompetku.entity.Transaction;
import com.dompetku.entity.User;
import com.dompetku.repository.TransactionRepository;
import com.dompetku.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    // Mengambil seluruh transaksi milik pengguna
    public List<Transaction> getAllTransactions(Long userId) {
        return transactionRepository
                .findByUserIdOrderByTransactionDateDesc(userId);
    }

    // Mengambil transaksi berdasarkan ID dan pemilik
    public Optional<Transaction> getTransactionById(
            Long id, Long userId) {
        return transactionRepository.findByIdAndUserId(id, userId);
    }

    // Menyimpan transaksi baru atau perubahan transaksi
    @Transactional
    public Transaction saveTransaction(
            Transaction transaction, Long userId) {

        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Pengguna tidak ditemukan."
                ));

        if (transaction.getId() != null) {
            Transaction existing = transactionRepository
                    .findByIdAndUserId(transaction.getId(), userId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Transaksi tidak ditemukan atau bukan milik Anda."
                    ));

            existing.setTransactionDate(transaction.getTransactionDate());
            existing.setType(transaction.getType());
            existing.setCategory(transaction.getCategory());
            existing.setAmount(transaction.getAmount());
            existing.setDescription(transaction.getDescription());

            return transactionRepository.save(existing);
        }

        transaction.setUser(currentUser);
        return transactionRepository.save(transaction);
    }

    // Menghapus transaksi berdasarkan pemilik
    @Transactional
    public void deleteTransaction(Long id, Long userId) {
        Transaction transaction = transactionRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Transaksi tidak ditemukan atau bukan milik Anda."
                ));

        transactionRepository.delete(transaction);
    }

    // Menghitung total pemasukan pengguna
    public BigDecimal getTotalIncome(Long userId) {
        return transactionRepository.findByUserIdAndType(
                userId, "PEMASUKAN"
        ).stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Menghitung total pengeluaran pengguna
    public BigDecimal getTotalExpense(Long userId) {
        return transactionRepository.findByUserIdAndType(
                userId, "PENGELUARAN"
        ).stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Menghitung saldo pengguna
    public BigDecimal getBalance(Long userId) {
        return getTotalIncome(userId)
                .subtract(getTotalExpense(userId));
    }

    // Mencari transaksi berdasarkan periode dan pemilik
    public List<Transaction> getTransactionsByPeriod(
            Long userId,
            LocalDate startDate,
            LocalDate endDate) {

        return transactionRepository
                .findByUserIdAndTransactionDateBetween(
                        userId, startDate, endDate
                );
    }

    // Mengambil kategori milik pengguna
    public List<Transaction> getUserTransactions(Long userId) {
        return transactionRepository.findDistinctByUserId(userId);
    }
}

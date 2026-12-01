package com.dompetku.repository;

import com.dompetku.entity.Transaction;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // Mengambil transaksi milik pengguna berdasarkan tanggal
    List<Transaction> findByUserIdOrderByTransactionDateDesc(
            Long userId
    );

    // Mengambil transaksi berdasarkan ID dan pemilik
    java.util.Optional<Transaction> findByIdAndUserId(
            Long id, Long userId
    );

    // Mengambil transaksi berdasarkan periode dan pemilik
    List<Transaction> findByUserIdAndTransactionDateBetween(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    // Menghitung transaksi berdasarkan jenis dan pemilik
    List<Transaction> findByUserIdAndType(
            Long userId,
            String type
    );

    // Mengambil kategori unik berdasarkan pemilik
    List<Transaction> findDistinctByUserId(Long userId);
}
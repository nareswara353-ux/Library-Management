package com.example.library.repository;

import com.example.library.entity.BorrowingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {

    List<BorrowingRecord> findByIsReturnedFalseAndBorrowDateBefore(LocalDate date);

    boolean existsByBookIdAndPatronIdAndIsReturnedFalse(Long bookId, Long patronId);

    List<BorrowingRecord> findByIsReturnedFalse();

    List<BorrowingRecord> findByPatronId(Long patronId);

    List<BorrowingRecord> findByBookId(Long bookId);
}
package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.entity.BorrowingRecord;
import com.example.library.entity.Patron;
import com.example.library.repository.BookRepository;
import com.example.library.repository.BorrowingRecordRepository;
import com.example.library.repository.PatronRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class BorrowingService {

    private static final int LOAN_PERIOD_DAYS = 30;
    private static final BigDecimal FINE_PER_DAY = new BigDecimal("5000");

    private final BorrowingRecordRepository borrowingRecordRepository;
    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;

    public BorrowingService(BorrowingRecordRepository borrowingRecordRepository,
                            BookRepository bookRepository,
                            PatronRepository patronRepository) {
        this.borrowingRecordRepository = borrowingRecordRepository;
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
    }

    public List<BorrowingRecord> getAllBorrowings() {
        return borrowingRecordRepository.findAll();
    }

    public List<BorrowingRecord> getOverdueBorrowings() {
        LocalDate overdueDate = LocalDate.now().minusDays(LOAN_PERIOD_DAYS);
        return borrowingRecordRepository.findByIsReturnedFalseAndBorrowDateBefore(overdueDate);
    }

    public List<BorrowingRecord> getActiveBorrowings() {
        return borrowingRecordRepository.findByIsReturnedFalse();
    }

    public Optional<BorrowingRecord> getBorrowingById(Long id) {
        return borrowingRecordRepository.findById(id);
    }

    @Transactional
    public BorrowingRecord borrowBook(Long bookId, Long patronId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Buku tidak ditemukan dengan ID: " + bookId));

        if (!book.getAvailable()) {
            throw new RuntimeException("Buku '" + book.getTitle() + "' sedang tidak tersedia.");
        }

        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new RuntimeException("Anggota tidak ditemukan dengan ID: " + patronId));

        boolean alreadyBorrowing = borrowingRecordRepository
                .existsByBookIdAndPatronIdAndIsReturnedFalse(bookId, patronId);
        if (alreadyBorrowing) {
            throw new RuntimeException("Anggota ini sudah meminjam buku tersebut dan belum dikembalikan.");
        }

        book.setAvailable(false);
        bookRepository.save(book);

        BorrowingRecord record = new BorrowingRecord(LocalDate.now(), book, patron);
        return borrowingRecordRepository.save(record);
    }

    @Transactional
    public BorrowingRecord returnBook(Long borrowingId) {
        BorrowingRecord record = borrowingRecordRepository.findById(borrowingId)
                .orElseThrow(() -> new RuntimeException("Data peminjaman tidak ditemukan dengan ID: " + borrowingId));

        if (record.getIsReturned()) {
            throw new RuntimeException("Buku ini sudah dikembalikan sebelumnya.");
        }

        LocalDate today = LocalDate.now();
        LocalDate dueDate = record.getBorrowDate().plusDays(LOAN_PERIOD_DAYS);

        BigDecimal fine = BigDecimal.ZERO;
        if (today.isAfter(dueDate)) {
            long daysLate = ChronoUnit.DAYS.between(dueDate, today);
            fine = FINE_PER_DAY.multiply(BigDecimal.valueOf(daysLate));
        }

        record.setReturnDate(today);
        record.setFine(fine);
        record.setIsReturned(true);

        Book book = record.getBook();
        book.setAvailable(true);
        bookRepository.save(book);

        return borrowingRecordRepository.save(record);
    }

    public long countActiveBorrowings() {
        return borrowingRecordRepository.findByIsReturnedFalse().size();
    }

    public long countOverdueBorrowings() {
        return getOverdueBorrowings().size();
    }
}
package com.example.library.service;

import com.example.library.exception.BusinessRuleException;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Member;
import com.example.library.repository.BookRepository;
import com.example.library.repository.FineRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.MemberRepository;
import com.example.library.repository.WaitingListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private FineRepository fineRepository;
    @Mock
    private FineCalculator fineCalculator;
    @Mock
    private WaitingListService waitingListService;
    @Mock
    private WaitingListRepository waitingListRepository;

    private LoanService loanService;
    private Clock clock;

    @BeforeEach
    void setUp() {
        Instant instant = Instant.parse("2023-01-01T00:00:00Z");
        clock = Clock.fixed(instant, ZoneId.of("UTC"));
        loanService = new LoanService(loanRepository, bookRepository, memberRepository, fineRepository,
                fineCalculator, clock, waitingListService, waitingListRepository);
    }

    @Test
    void borrow_shouldAddToWaitingListWhenNoCopiesAvailable() {
        Member member = new Member();
        Book book = new Book("123", "Test Book", "Author", "Genre", 2023, 1);
        book.setAvailableCopies(0);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(loanRepository.countByMemberIdAndReturnedOnIsNull(1L)).thenReturn(0L);
        when(waitingListRepository.existsByBookAndMember(any(), any())).thenReturn(false);
        when(loanRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        BusinessRuleException thrown = assertThrows(BusinessRuleException.class,
                () -> loanService.borrow(1L, 2L));
        assertEquals("No copies of 'Test Book' are available. Added to waiting list.", thrown.getMessage());
    }

    @Test
    void borrow_shouldAllowCheckoutWhenMemberOnWaitingListAndCopiesBecomeAvailable() {
        Member member = new Member();
        Book book = new Book("123", "Test Book", "Author", "Genre", 2023, 1);
        // Simulate a copy becoming available
        book.setAvailableCopies(1);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(loanRepository.countByMemberIdAndReturnedOnIsNull(1L)).thenReturn(0L);
        when(waitingListRepository.existsByBookAndMember(any(), any())).thenReturn(true);
        when(loanRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // This should not throw an exception about no copies available
        // It might throw if the waiting list logic isn't fully implemented in this test setup,
        // but the key is it proceeds to check out.
        // Note: In a real test, we'd mock the book.save() and ensure the checkout happens.
        // Here we just verify it doesn't throw the "No copies" exception.
        Loan loan = loanService.borrow(1L, 2L);
        assertEquals(book, loan.getBook());
        assertEquals(member, loan.getMember());
    }
}

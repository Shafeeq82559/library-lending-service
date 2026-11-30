package com.example.library.controller;

import com.example.library.dto.RegisterMemberRequest;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Member;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.MemberRepository;
import com.example.library.service.EmailSender;
import com.example.library.service.LoanService;
import com.example.library.service.MemberService;
import com.example.library.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private EmailSender emailSender;

    private Member member;
    private Book book;

    @BeforeEach
    void setUp() {
        member = memberRepository.save(new Member("Alice", "alice@example.com", "12345"));
        book = bookRepository.save(new Book("123", "Test Book", "Author"));
        emailSender.clearSentEmails();
    }

    @Test
    void sendReminders_sendsEmailForDueSoonLoan() throws Exception {
        LocalDate dueDate = LocalDate.now().plusDays(2);
        Loan loan = loanRepository.save(new Loan(book, member, LocalDate.now(), dueDate));

        mockMvc.perform(post("/api/members/" + member.getId() + "/reminders/send"))
                .andExpect(status().isOk());

        var sentEmails = emailSender.getSentEmails();
        org.junit.jupiter.api.Assertions.assertEquals(1, sentEmails.size());
        org.junit.jupiter.api.Assertions.assertTrue(sentEmails.get(0).getTo().contains(member.getEmail()));
        org.junit.jupiter.api.Assertions.assertTrue(sentEmails.get(0).getSubject().contains("Test Book"));
    }
}

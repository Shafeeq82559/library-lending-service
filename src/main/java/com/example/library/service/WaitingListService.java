package com.example.library.service;

import com.example.library.exception.BusinessRuleException;
import com.example.library.model.Book;
import com.example.library.model.Member;
import com.example.library.model.WaitingList;
import com.example.library.repository.WaitingListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class WaitingListService {

    private final WaitingListRepository waitingListRepository;

    public WaitingListService(WaitingListRepository waitingListRepository) {
        this.waitingListRepository = waitingListRepository;
    }

    @Transactional
    public void addMemberToWaitingList(Book book, Member member) {
        if (book.hasAvailableCopy()) {
            throw BusinessRuleException.rejected("Copies are available, no need to wait");
        }
        if (waitingListRepository.existsByBookAndMember(book, member)) {
            throw BusinessRuleException.rejected("Member is already on the waiting list");
        }
        waitingListRepository.save(new WaitingList(book, member, LocalDateTime.now()));
    }

    @Transactional(readOnly = true)
    public WaitingList getNextInLine(Book book) {
        return waitingListRepository.findFirstByBookOrderByRequestedAtAsc(book)
                .orElse(null);
    }

    @Transactional
    public void removeFromWaitingList(Long waitingListId) {
        WaitingList entry = waitingListRepository.findById(waitingListId)
                .orElseThrow(() -> BusinessRuleException.notFound("WaitingList entry", waitingListId));
        waitingListRepository.delete(entry);
    }
}

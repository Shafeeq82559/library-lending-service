package com.example.library.repository;

import com.example.library.model.Book;
import com.example.library.model.WaitingList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WaitingListRepository extends JpaRepository<WaitingList, Long> {

    Optional<WaitingList> findFirstByBookOrderByRequestedAtAsc(Book book);

    boolean existsByBookAndMember(Book book, Member member);
}

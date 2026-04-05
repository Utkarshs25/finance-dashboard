package com.finance.dashboard.service.impl;

import com.finance.dashboard.dto.request.TransactionRequest;
import com.finance.dashboard.dto.response.PagedResponse;
import com.finance.dashboard.dto.response.TransactionResponse;
import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.enums.TransactionType;
import com.finance.dashboard.exception.AppException;
import com.finance.dashboard.exception.ResourceNotFoundException;
import com.finance.dashboard.repository.TransactionRepository;
import com.finance.dashboard.repository.UserRepository;
import com.finance.dashboard.service.TransactionService;
import com.finance.dashboard.util.Mapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public TransactionResponse create(TransactionRequest request, String username) {
        User creator = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException("User not found: " + username, HttpStatus.NOT_FOUND));

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory().trim())
                .date(request.getDate())
                .notes(request.getNotes())
                .createdBy(creator)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transaction created: {} {} by {}", saved.getType(), saved.getAmount(), username);
        return Mapper.toTransactionResponse(saved);
    }

    @Override
    public PagedResponse<TransactionResponse> getAll(int page, int size,
                                                      TransactionType type,
                                                      String category,
                                                      LocalDate from,
                                                      LocalDate to) {
        // Always sort by date descending — most recent first
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());

        Page<Transaction> result;

        // Apply filters based on what was provided
        if (type != null && category != null) {
            result = transactionRepository.findByTypeAndCategoryIgnoreCaseAndDeletedFalse(type, category, pageable);
        } else if (type != null) {
            result = transactionRepository.findByTypeAndDeletedFalse(type, pageable);
        } else if (category != null) {
            result = transactionRepository.findByCategoryIgnoreCaseAndDeletedFalse(category, pageable);
        } else if (from != null && to != null) {
            if (from.isAfter(to)) {
                throw new AppException("'from' date cannot be after 'to' date.", HttpStatus.BAD_REQUEST);
            }
            result = transactionRepository.findByDateBetweenAndDeletedFalse(from, to, pageable);
        } else {
            result = transactionRepository.findByDeletedFalse(pageable);
        }

        return PagedResponse.from(result.map(Mapper::toTransactionResponse));
    }

    @Override
    public TransactionResponse getById(Long id) {
        Transaction t = findActiveOrThrow(id);
        return Mapper.toTransactionResponse(t);
    }

    @Override
    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction t = findActiveOrThrow(id);

        t.setAmount(request.getAmount());
        t.setType(request.getType());
        t.setCategory(request.getCategory().trim());
        t.setDate(request.getDate());
        t.setNotes(request.getNotes());

        log.info("Transaction {} updated", id);
        return Mapper.toTransactionResponse(transactionRepository.save(t));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Transaction t = findActiveOrThrow(id);
        // Soft delete — record stays in DB for audit purposes
        t.setDeleted(true);
        transactionRepository.save(t);
        log.info("Transaction {} soft-deleted", id);
    }

    private Transaction findActiveOrThrow(Long id) {
        return transactionRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));
    }
}

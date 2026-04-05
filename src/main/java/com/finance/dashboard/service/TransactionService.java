package com.finance.dashboard.service;

import com.finance.dashboard.dto.request.TransactionRequest;
import com.finance.dashboard.dto.response.PagedResponse;
import com.finance.dashboard.dto.response.TransactionResponse;
import com.finance.dashboard.enums.TransactionType;

import java.time.LocalDate;

public interface TransactionService {

    TransactionResponse create(TransactionRequest request, String username);

    PagedResponse<TransactionResponse> getAll(int page, int size,
                                               TransactionType type,
                                               String category,
                                               LocalDate from,
                                               LocalDate to);

    TransactionResponse getById(Long id);

    TransactionResponse update(Long id, TransactionRequest request);

    void delete(Long id);
}

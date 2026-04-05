package com.finance.dashboard.util;

import com.finance.dashboard.dto.response.TransactionResponse;
import com.finance.dashboard.dto.response.UserResponse;
import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.User;

/**
 * Simple static mapper to convert entities → response DTOs.
 * Keeps mapping logic in one place so it's easy to update.
 * (For larger projects, consider MapStruct instead.)
 */
public class Mapper {

    private Mapper() {
        // Utility class — prevent instantiation
    }

    public static UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public static TransactionResponse toTransactionResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .amount(t.getAmount())
                .type(t.getType())
                .category(t.getCategory())
                .date(t.getDate())
                .notes(t.getNotes())
                .createdBy(t.getCreatedBy() != null ? t.getCreatedBy().getUsername() : null)
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }
}

package com.finance.dashboard.service;

import com.finance.dashboard.dto.request.TransactionRequest;
import com.finance.dashboard.dto.response.TransactionResponse;
import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.enums.Role;
import com.finance.dashboard.enums.TransactionType;
import com.finance.dashboard.exception.AppException;
import com.finance.dashboard.exception.ResourceNotFoundException;
import com.finance.dashboard.repository.TransactionRepository;
import com.finance.dashboard.repository.UserRepository;
import com.finance.dashboard.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionService Tests")
class TransactionServiceTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private User adminUser;
    private Transaction sampleTransaction;
    private TransactionRequest sampleRequest;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1L).username("admin").role(Role.ADMIN).active(true).build();

        sampleRequest = new TransactionRequest();
        sampleRequest.setAmount(new BigDecimal("5000.00"));
        sampleRequest.setType(TransactionType.INCOME);
        sampleRequest.setCategory("Salary");
        sampleRequest.setDate(LocalDate.now());
        sampleRequest.setNotes("Monthly salary");

        sampleTransaction = Transaction.builder()
                .id(1L)
                .amount(new BigDecimal("5000.00"))
                .type(TransactionType.INCOME)
                .category("Salary")
                .date(LocalDate.now())
                .notes("Monthly salary")
                .createdBy(adminUser)
                .deleted(false)
                .build();
    }

    @Test
    @DisplayName("Create: saves transaction and returns response DTO")
    void create_validRequest_savesAndReturns() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(sampleTransaction);

        TransactionResponse response = transactionService.create(sampleRequest, "admin");

        assertThat(response.getAmount()).isEqualByComparingTo("5000.00");
        assertThat(response.getType()).isEqualTo(TransactionType.INCOME);
        assertThat(response.getCategory()).isEqualTo("Salary");
        assertThat(response.getCreatedBy()).isEqualTo("admin");
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Create: throws 404 when creator username not found")
    void create_unknownUser_throwsNotFound() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.create(sampleRequest, "ghost"))
                .isInstanceOf(AppException.class);
    }

    @Test
    @DisplayName("GetById: returns response for existing non-deleted transaction")
    void getById_exists_returnsResponse() {
        when(transactionRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleTransaction));

        TransactionResponse response = transactionService.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getCategory()).isEqualTo("Salary");
    }

    @Test
    @DisplayName("GetById: throws 404 when transaction not found or deleted")
    void getById_notFound_throws404() {
        when(transactionRepository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Delete: soft-deletes by setting deleted=true, not removing the record")
    void delete_existingTransaction_softDeletes() {
        when(transactionRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleTransaction));
        when(transactionRepository.save(any())).thenReturn(sampleTransaction);

        transactionService.delete(1L);

        assertThat(sampleTransaction.isDeleted()).isTrue();
        verify(transactionRepository).save(sampleTransaction);
        // Verify it was NOT hard-deleted
        verify(transactionRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("getAll: throws BAD_REQUEST when 'from' date is after 'to' date")
    void getAll_invalidDateRange_throwsBadRequest() {
        LocalDate from = LocalDate.now();
        LocalDate to   = LocalDate.now().minusDays(10); // to before from

        assertThatThrownBy(() -> transactionService.getAll(0, 10, null, null, from, to))
                .isInstanceOf(AppException.class)
                .hasMessageContaining("'from' date cannot be after");
    }
}

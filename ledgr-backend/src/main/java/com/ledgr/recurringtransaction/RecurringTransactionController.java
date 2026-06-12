package com.ledgr.recurringtransaction;

import com.ledgr.recurringtransaction.dto.RecurringTransactionRequest;
import com.ledgr.recurringtransaction.dto.RecurringTransactionResponse;
import com.ledgr.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recurring")
public class RecurringTransactionController {

    private final RecurringTransactionService recurringTransactionService;

    public RecurringTransactionController(RecurringTransactionService recurringTransactionService) {
        this.recurringTransactionService = recurringTransactionService;
    }

    @GetMapping
    public List<RecurringTransactionResponse> list(@AuthenticationPrincipal User user) {
        return recurringTransactionService.list(user.getId());
    }

    @PostMapping
    public ResponseEntity<RecurringTransactionResponse> create(@AuthenticationPrincipal User user,
                                                               @Valid @RequestBody RecurringTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recurringTransactionService.create(user.getId(), request));
    }

    @PutMapping("/{id}")
    public RecurringTransactionResponse update(@AuthenticationPrincipal User user, @PathVariable Long id,
                                               @Valid @RequestBody RecurringTransactionRequest request) {
        return recurringTransactionService.update(user.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user, @PathVariable Long id) {
        recurringTransactionService.delete(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}

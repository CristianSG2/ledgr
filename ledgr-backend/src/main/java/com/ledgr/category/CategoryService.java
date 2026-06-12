package com.ledgr.category;

import com.ledgr.budget.BudgetRepository;
import com.ledgr.category.dto.CategoryRequest;
import com.ledgr.category.dto.CategoryResponse;
import com.ledgr.config.exception.BadRequestException;
import com.ledgr.config.exception.ForbiddenException;
import com.ledgr.config.exception.NotFoundException;
import com.ledgr.recurringtransaction.RecurringTransactionRepository;
import com.ledgr.transaction.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final RecurringTransactionRepository recurringTransactionRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           TransactionRepository transactionRepository,
                           BudgetRepository budgetRepository,
                           RecurringTransactionRepository recurringTransactionRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.recurringTransactionRepository = recurringTransactionRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list(Long userId) {
        return categoryRepository.findAllVisibleToUser(userId).stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional
    public CategoryResponse create(Long userId, CategoryRequest request) {
        Category category = new Category(request.name(), request.icon(), request.color(), request.type(), userId);
        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long userId, Long id, CategoryRequest request) {
        Category category = findOwnedCategory(userId, id);
        category.setName(request.name());
        category.setIcon(request.icon());
        category.setColor(request.color());
        category.setType(request.type());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Category category = findOwnedCategory(userId, id);
        if (transactionRepository.existsByCategoryId(id)
                || budgetRepository.existsByCategoryId(id)
                || recurringTransactionRepository.existsByCategoryId(id)) {
            throw new BadRequestException("Category is in use and cannot be deleted");
        }
        categoryRepository.delete(category);
    }

    /**
     * Returns the category if it exists and is visible to the user (system or own).
     */
    @Transactional(readOnly = true)
    public Category getVisibleCategory(Long userId, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category not found"));
        if (!category.isSystem() && !category.getUserId().equals(userId)) {
            throw new NotFoundException("Category not found");
        }
        return category;
    }

    private Category findOwnedCategory(Long userId, Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found"));
        if (category.isSystem()) {
            throw new ForbiddenException("System categories cannot be modified");
        }
        if (!category.getUserId().equals(userId)) {
            throw new NotFoundException("Category not found");
        }
        return category;
    }
}

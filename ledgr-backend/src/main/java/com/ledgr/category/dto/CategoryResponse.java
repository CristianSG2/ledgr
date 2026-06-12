package com.ledgr.category.dto;

import com.ledgr.category.Category;
import com.ledgr.common.TransactionType;

public record CategoryResponse(Long id, String name, String icon, String color, TransactionType type,
                               boolean system) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getIcon(),
                category.getColor(), category.getType(), category.isSystem());
    }
}

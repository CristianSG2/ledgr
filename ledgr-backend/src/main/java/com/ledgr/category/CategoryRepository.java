package com.ledgr.category;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("select c from Category c where c.userId is null or c.userId = :userId order by c.id")
    List<Category> findAllVisibleToUser(@Param("userId") Long userId);

    long countByUserIdIsNull();

    List<Category> findByUserIdIsNull();
}

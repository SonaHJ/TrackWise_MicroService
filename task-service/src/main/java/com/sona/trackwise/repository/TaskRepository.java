package com.sona.trackwise.repository;

import com.sona.trackwise.entity.Task;
import com.sona.trackwise.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Integer> {
    List<Task> findByCreatedUserId(Integer createdUserId);
    
    List<Task> findByCategoryId(Integer categoryId);
    
    List<Task> findBySubcategoryId(Integer subcategoryId);
    
    List<Task> findByCategoryIdAndSubcategoryId(Integer categoryId, Integer subcategoryId);
    
    List<Task> findByCategoryIdAndSubcategoryIdIn(Integer categoryId, List<Integer> subcategoryIds);

    @Query("SELECT t FROM Task t WHERE " +
           "(:categoryId IS NULL OR t.category.id = :categoryId) AND " +
           "(:subcategoryIds IS NULL OR t.subcategory.id IN :subcategoryIds) AND " +
           "(:statuses IS NULL OR t.status IN :statuses) AND " +
           "(:title IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :title, '%')))")
    Page<Task> findTasksByFilters(@Param("categoryId") Integer categoryId,
                                   @Param("subcategoryIds") List<Integer> subcategoryIds,
                                   @Param("statuses") List<TaskStatus> statuses,
                                   @Param("title") String title,
                                   Pageable pageable);

    void deleteByIdAndCreatedUserId(Integer id, Integer createdUserId);

    boolean existsByIdAndCreatedUserId(Integer id, Integer createdUserId);
    
    // For notification service
    List<Task> findByDueDateAndCompleted(LocalDate dueDate, boolean completed);
    
    List<Task> findByDueDateBetweenAndCompleted(LocalDate startDate, LocalDate endDate, boolean completed);
    
    List<Task> findByDueDateBeforeAndCompleted(LocalDate date, boolean completed);
}

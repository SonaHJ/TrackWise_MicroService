package com.sona.trackwise.controller;

import com.sona.trackwise.dto.TaskRequest;
import com.sona.trackwise.dto.TaskResponse;
import com.sona.trackwise.entity.TaskStatus;
import com.sona.trackwise.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("tasks")
@RequiredArgsConstructor
@Tag(name = "Task Management", description = "APIs for managing user tasks")
public class TaskController {

    private final TaskService taskService;

    @GetMapping("/all")
    @Operation(summary = "Get all tasks")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved all tasks")
    public ResponseEntity<Page<TaskResponse>> getAllTasks(@RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(taskService.getAllTasks(page, size));
    }

    @GetMapping
    @Operation(summary = "Get all tasks for a user")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved tasks")
    public ResponseEntity<List<TaskResponse>> getAllTasksByCreatedUserId(@PathVariable Integer createdUserId) {
        return ResponseEntity.ok(taskService.getAllTasksByCreatedUserId(createdUserId));
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get all tasks by category")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved tasks by category")
    public ResponseEntity<List<TaskResponse>> getTasksByCategory(@PathVariable Integer categoryId) {
        return ResponseEntity.ok(taskService.getTasksByCategory(categoryId));
    }

    @GetMapping("/subcategory/{subcategoryId}")
    @Operation(summary = "Get all tasks by subcategory")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved tasks by subcategory")
    public ResponseEntity<List<TaskResponse>> getTasksBySubcategory(@PathVariable Integer subcategoryId) {
        return ResponseEntity.ok(taskService.getTasksBySubcategory(subcategoryId));
    }

    @GetMapping("/filter")
    @Operation(summary = "Get tasks filtered by category, subcategories, statuses, and title with pagination",
               description = "All filter parameters are optional. Returns paginated tasks matching the provided filters. Multiple values can be provided for subcategoryIds and statuses. Title search is case-insensitive and matches partial text.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved filtered tasks")
    public ResponseEntity<Page<TaskResponse>> getTasksByFilters(
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) List<Integer> subcategoryIds,
            @RequestParam(required = false) List<TaskStatus> statuses,
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(taskService.getTasksByFilters(categoryId, subcategoryIds, statuses, title, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a task by ID")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the task")
    @ApiResponse(responseCode = "404", description = "Task not found")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Integer id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new task")
    @ApiResponse(responseCode = "201", description = "Task created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    public TaskResponse createTask(
            @Valid @RequestBody TaskRequest taskRequest) {
        return taskService.createTask(taskRequest, 1);
    }

    @PutMapping("/{id}/{userId}")
    @Operation(summary = "Update an existing task")
    @ApiResponse(responseCode = "200", description = "Task updated successfully")
    @ApiResponse(responseCode = "404", description = "Task not found")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    public TaskResponse updateTask(
            @PathVariable Integer userId,
            @PathVariable Integer id,
            @Valid @RequestBody TaskRequest taskRequest) {
        return taskService.updateTask(id, taskRequest, userId);
    }

    @DeleteMapping("/{id}/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a task by ID and userId")
    @ApiResponse(responseCode = "204", description = "Task deleted successfully")
    @ApiResponse(responseCode = "404", description = "Task not found")
    @ApiResponse(responseCode = "403", description = "Forbidden - task does not belong to user")
    public void deleteTask(
            @PathVariable Integer id,
            @PathVariable Integer taskId) {
        taskService.deleteTask(id, taskId);
    }
}

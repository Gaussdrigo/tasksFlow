package com.example.task.flow.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.task.flow.dto.TaskRequest;
import com.example.task.flow.dto.TaskResponse;
import com.example.task.flow.exception.ResourceNotFoundException;
import com.example.task.flow.model.Task;
import com.example.task.flow.repository.TaskRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository repository;

    public List<TaskResponse> getAllTasks(Boolean completed) {

        List<Task> tasks;

        if (completed != null) {
            tasks = repository.findByCompleted(completed);
        } else {
            tasks = repository.findAll();
        }

        List<TaskResponse> responses = tasks.stream()
                .map(this::mapToResponse)
                .toList();

        return responses;
    }

    public TaskResponse createTask(TaskRequest request) {

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .build();

        Task savedTask = repository.save(task);

        TaskResponse response = mapToResponse(savedTask);

        return response;
    }

    private TaskResponse mapToResponse(Task task) {

        TaskResponse response = TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .priority(task.getPriority())
                .completed(task.isCompleted())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();

        return response;
    }
    public TaskResponse getTaskById(Long id) {
        Task task = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id)
                );
        return mapToResponse(task);
    }
    public void deleteTask(Long id) {

        Task task = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id)
                );

        repository.delete(task);
    }
    public TaskResponse updateTask(Long id, TaskRequest request) {

        Task task = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id)
                );

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());

        Task updatedTask = repository.save(task);

        return mapToResponse(updatedTask);
    }

    public TaskResponse toggleTaskCompletion(Long id) {

        Task task = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found with id: " + id)
                );

        boolean currentStatus = task.isCompleted();

        task.setCompleted(!currentStatus);

        Task updatedTask = repository.save(task);

        return mapToResponse(updatedTask);
    }

}

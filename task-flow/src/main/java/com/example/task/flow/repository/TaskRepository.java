package com.example.task.flow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.task.flow.model.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByCompleted(boolean completed);
}

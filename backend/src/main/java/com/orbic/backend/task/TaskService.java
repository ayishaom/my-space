
package com.orbic.backend.task;

import com.orbic.backend.application.Application;
import com.orbic.backend.application.ApplicationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ApplicationRepository applicationRepository;

    public TaskService(
            TaskRepository taskRepository,
            ApplicationRepository applicationRepository
    ) {
        this.taskRepository = taskRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(TaskResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        return TaskResponse.from(findTask(id));
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        String title = validateTitle(request.title());

        Application application = null;

        if (request.applicationId() != null) {
            application = applicationRepository
                    .findById(request.applicationId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Application not found: " + request.applicationId()
                    ));
        }

        Task task = new Task(
                title,
                request.description(),
                request.dueDate(),
                request.priority(),
                application
        );

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskUpdateRequest request) {
        Task task = findTask(id);

        if (request.title() != null) {
            task.setTitle(validateTitle(request.title()));
        }

        if (request.description() != null) {
            task.setDescription(request.description());
        }

        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }

        if (request.priority() != null) {
            task.setPriority(request.priority());
        }

        if (request.completed() != null) {
            task.setCompleted(request.completed());
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {
        Task task = findTask(id);
        taskRepository.delete(task);
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found: " + id
                ));
    }

    private String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task title is required"
            );
        }

        String trimmed = title.trim();

        if (trimmed.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task title must be 255 characters or fewer"
            );
        }

        return trimmed;
    }
}

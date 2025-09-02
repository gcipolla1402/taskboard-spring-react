package com.example.taskboard;

import com.example.taskboard.model.ColumnStatus;
import com.example.taskboard.model.Task;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api")
public class TaskBoardApi {

    private final List<ColumnStatus> columns = new ArrayList<>();
    private final List<Task> tasks = new CopyOnWriteArrayList<>();
    private final AtomicLong taskSeq = new AtomicLong(3);

    public TaskBoardApi() {
        // Colunas do board 1 (fixas)
        columns.addAll(List.of(
                new ColumnStatus(1L, "A Fazer", 1, 1L),
                new ColumnStatus(2L, "Em Progresso", 2, 1L),
                new ColumnStatus(3L, "Concluído", 3, 1L)
        ));

        // Tarefas iniciais (exemplo)
        tasks.add(new Task(1L, "Estudar Spring Boot", "Ler documentação", 3, LocalDateTime.now(), 1L));
        tasks.add(new Task(2L, "Implementar API", "Criar endpoints", 2, LocalDateTime.now(), 2L));
        tasks.add(new Task(3L, "Testar aplicação", "Verificar fluxo", 4, LocalDateTime.now(), 3L));
    }

    // ---- Columns ----
    @GetMapping("/columns/board/{boardId}")
    public List<ColumnStatus> getColumns(@PathVariable Long boardId) {
        return columns.stream().filter(c -> Objects.equals(c.boardId(), boardId)).toList();
    }

    // ---- Tasks ----
    @GetMapping("/tasks")
    public List<Task> getTasks() {
        return tasks;
    }

    public record CreateTaskDTO(String title, String description, Integer priority, Long statusId) {}
    public record UpdateTaskDTO(String title, String description, Integer priority, Long statusId) {}

    @PostMapping("/tasks")
    public Task create(@RequestBody CreateTaskDTO body) {
        Task t = new Task(
                taskSeq.incrementAndGet(),
                body.title() == null ? "Sem título" : body.title(),
                body.description() == null ? "" : body.description(),
                body.priority() == null ? 3 : body.priority(),
                LocalDateTime.now(),
                body.statusId() == null ? 1L : body.statusId()
        );
        tasks.add(t);
        return t;
    }

    @PutMapping("/tasks/{id}")
    public Task update(@PathVariable Long id, @RequestBody UpdateTaskDTO body) {
        for (int i = 0; i < tasks.size(); i++) {
            Task old = tasks.get(i);
            if (Objects.equals(old.id(), id)) {
                Task updated = new Task(
                        old.id(),
                        body.title() != null ? body.title() : old.title(),
                        body.description() != null ? body.description() : old.description(),
                        body.priority() != null ? body.priority() : old.priority(),
                        old.createdAt(),
                        body.statusId() != null ? body.statusId() : old.statusId()
                );
                tasks.set(i, updated);
                return updated;
            }
        }
        throw new NoSuchElementException("Task " + id + " não encontrada");
    }

    @DeleteMapping("/tasks/{id}")
    public void delete(@PathVariable Long id) {
        tasks.removeIf(t -> Objects.equals(t.id(), id));
    }
}


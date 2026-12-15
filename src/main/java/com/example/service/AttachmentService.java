package com.example.service;

import com.example.dto.AttachmentResponseDto;
import com.example.entity.Attachment;
import com.example.entity.Task;
import com.example.file.FileStorageService;
import com.example.file.FileTypeDetector;
import com.example.repo.AttachmentRepository;
import com.example.repo.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private static final int MAX_PER_TASK = 20;

    private final TaskRepository taskRepository;
    private final AttachmentRepository attachmentRepository;
    private final FileStorageService storage;

    @Transactional
    public List<AttachmentResponseDto> add(Long userId, Long taskId, List<MultipartFile> files) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));

        if (files == null || files.isEmpty()) throw bad("No files sent");
        if (task.getAttachments().size() + files.size() > MAX_PER_TASK)
            throw bad("A task can have at most " + MAX_PER_TASK + " attachments");

        List<String> stored = new ArrayList<>();
        try {
            for (MultipartFile f : files) {
                if (f.isEmpty()) throw bad("Empty file");
                FileTypeDetector.Detected d = FileTypeDetector.detect(f);
                String name = storage.store(f, d.ext());
                stored.add(name);

                Attachment a = new Attachment();
                a.setTask(task);
                a.setStoredName(name);
                a.setOriginalName(cleanName(f.getOriginalFilename()));
                a.setContentType(d.contentType());
                a.setSize(f.getSize());
                task.getAttachments().add(a);
            }

            Task saved = taskRepository.saveAndFlush(task);

            // new attachments from the saved task (ids are filled in), matched by their random disk names
            return saved.getAttachments().stream()
                    .filter(a -> stored.contains(a.getStoredName()))
                    .map(a -> toDto(taskId, a))
                    .toList();

        } catch (Exception e) {
            stored.forEach(storage::delete);                       // don't leave orphan files
            if (e instanceof ResponseStatusException r) throw r;
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Upload failed");
        }
    }

    @Transactional(readOnly = true)
    public List<AttachmentResponseDto> list(Long userId, Long taskId) {
        Task task = taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        return task.getAttachments().stream().map(a -> toDto(taskId, a)).toList();
    }

    @Transactional(readOnly = true)
    public Attachment getOwned(Long userId, Long taskId, Long id) {
        return attachmentRepository.findByIdAndTaskIdAndTaskUserId(id, taskId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attachment not found"));
    }

    @Transactional
    public void delete(Long userId, Long taskId, Long id) {
        Attachment a = getOwned(userId, taskId, id);
        String name = a.getStoredName();
        a.getTask().getAttachments().remove(a);                    // orphanRemoval deletes the row
        afterCommit(() -> storage.delete(name));
    }

    public static AttachmentResponseDto toDto(Long taskId, Attachment a) {
        return new AttachmentResponseDto(a.getId(), a.getOriginalName(), a.getContentType(),
                a.getSize(), FileTypeDetector.isInline(a.getContentType()),
                "/tasks/" + taskId + "/attachments/" + a.getId());
    }

    // runs the callback only if the DB transaction commits
    public static void afterCommit(Runnable r) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { r.run(); }
        });
    }

    private String cleanName(String n) {
        if (n == null) return "file";
        String base = Path.of(n).getFileName().toString();
        return base.length() > 200 ? base.substring(0, 200) : base;
    }

    private ResponseStatusException bad(String m) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, m);
    }
}

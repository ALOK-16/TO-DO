package com.example.controller;

import com.example.dto.AttachmentResponseDto;
import com.example.entity.Attachment;
import com.example.file.FileStorageService;
import com.example.file.FileTypeDetector;
import com.example.securityconfig.UserDetail;
import com.example.service.AttachmentService;
import org.springframework.core.io.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/tasks/{taskId}/attachments")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService service;
    private final FileStorageService storage;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public List<AttachmentResponseDto> upload(@AuthenticationPrincipal UserDetail me,
                                              @PathVariable Long taskId,
                                              @RequestParam("files") List<MultipartFile> files) {
        return service.add(me.getId(), taskId, files);
    }

    @GetMapping
    public List<AttachmentResponseDto> list(@AuthenticationPrincipal UserDetail me,
                                            @PathVariable Long taskId) {
        return service.list(me.getId(), taskId);
    }

    // add ?download=true to force a download
    @GetMapping("/{id}")
    public ResponseEntity<Resource> open(@AuthenticationPrincipal UserDetail me,
                                         @PathVariable Long taskId, @PathVariable Long id,
                                         @RequestParam(defaultValue = "false") boolean download) {
        Attachment a = service.getOwned(me.getId(), taskId, id);
        Resource file = storage.load(a.getStoredName());
        if (!file.exists()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "File missing");

        boolean inline = !download && FileTypeDetector.isInline(a.getContentType());
        ContentDisposition cd = (inline ? ContentDisposition.inline() : ContentDisposition.attachment())
                .filename(a.getOriginalName(), StandardCharsets.UTF_8).build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(a.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, cd.toString())
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS).cachePrivate())
                .body(file);          // Spring also serves Range requests, so audio seeking works
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetail me,
                       @PathVariable Long taskId, @PathVariable Long id) {
        service.delete(me.getId(), taskId, id);
    }
}
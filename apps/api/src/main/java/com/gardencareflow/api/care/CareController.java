package com.gardencareflow.api.care;

import com.gardencareflow.api.care.dto.CreateNoteRequest;
import com.gardencareflow.api.care.dto.CreatePestIssueRequest;
import com.gardencareflow.api.care.dto.NoteResponse;
import com.gardencareflow.api.care.dto.PestIssueResponse;
import com.gardencareflow.api.security.SecurityUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/plants/{plantId}")
@Tag(name = "Cuidados (notas e pragas)")
public class CareController {

    private final CareService careService;

    public CareController(CareService careService) {
        this.careService = careService;
    }

    @GetMapping("/notes")
    public List<NoteResponse> listNotes(@PathVariable UUID plantId) {
        return careService.listNotes(SecurityUtils.currentUserId(), plantId);
    }

    @PostMapping("/notes")
    public ResponseEntity<NoteResponse> addNote(@PathVariable UUID plantId,
                                                @Valid @RequestBody CreateNoteRequest request) {
        NoteResponse created = careService.addNote(SecurityUtils.currentUserId(), plantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/pest-issues")
    public List<PestIssueResponse> listPestIssues(@PathVariable UUID plantId) {
        return careService.listPestIssues(SecurityUtils.currentUserId(), plantId);
    }

    @PostMapping("/pest-issues")
    public ResponseEntity<PestIssueResponse> addPestIssue(@PathVariable UUID plantId,
                                                          @Valid @RequestBody CreatePestIssueRequest request) {
        PestIssueResponse created = careService.addPestIssue(SecurityUtils.currentUserId(), plantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}

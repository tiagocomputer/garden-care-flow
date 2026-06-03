package com.gardencareflow.api.care;

import com.gardencareflow.api.care.dto.CreateNoteRequest;
import com.gardencareflow.api.care.dto.CreatePestIssueRequest;
import com.gardencareflow.api.care.dto.NoteResponse;
import com.gardencareflow.api.care.dto.PestIssueResponse;
import com.gardencareflow.api.plant.PlantInstance;
import com.gardencareflow.api.plant.PlantInstanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CareService {

    private final PlantInstanceService plantService;
    private final NoteRepository noteRepository;
    private final PestIssueRepository pestIssueRepository;

    public CareService(PlantInstanceService plantService, NoteRepository noteRepository,
                       PestIssueRepository pestIssueRepository) {
        this.plantService = plantService;
        this.noteRepository = noteRepository;
        this.pestIssueRepository = pestIssueRepository;
    }

    @Transactional
    public NoteResponse addNote(UUID userId, UUID plantId, CreateNoteRequest request) {
        PlantInstance plant = plantService.requireOwned(userId, plantId);
        Note note = new Note();
        note.setUser(plant.getUser());
        note.setPlantInstance(plant);
        note.setTitle(request.title());
        note.setContent(request.content());
        return NoteResponse.from(noteRepository.save(note));
    }

    @Transactional(readOnly = true)
    public List<NoteResponse> listNotes(UUID userId, UUID plantId) {
        plantService.requireOwned(userId, plantId);
        return noteRepository.findByPlantInstanceIdOrderByCreatedAtDesc(plantId).stream()
                .map(NoteResponse::from)
                .toList();
    }

    @Transactional
    public PestIssueResponse addPestIssue(UUID userId, UUID plantId, CreatePestIssueRequest request) {
        PlantInstance plant = plantService.requireOwned(userId, plantId);
        PestIssue issue = new PestIssue();
        issue.setUser(plant.getUser());
        issue.setPlantInstance(plant);
        issue.setOccurredAt(request.occurredAt() != null ? request.occurredAt() : Instant.now());
        issue.setDescription(request.description());
        issue.setPestType(request.pestType());
        issue.setActionTaken(request.actionTaken());
        return PestIssueResponse.from(pestIssueRepository.save(issue));
    }

    @Transactional(readOnly = true)
    public List<PestIssueResponse> listPestIssues(UUID userId, UUID plantId) {
        plantService.requireOwned(userId, plantId);
        return pestIssueRepository.findByPlantInstanceIdOrderByOccurredAtDesc(plantId).stream()
                .map(PestIssueResponse::from)
                .toList();
    }
}

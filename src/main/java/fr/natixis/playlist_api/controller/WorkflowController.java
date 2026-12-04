package fr.natixis.playlist_api.controller;


import fr.natixis.playlist_api.dto.workflow.QuickStartRequest;
import fr.natixis.playlist_api.dto.workflow.QuickStartResponse;
import fr.natixis.playlist_api.service.PlaylistWorkflowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workflows")
@Tag(name = "Workflows", description = "Multi-step operations")
public class WorkflowController {

    private final PlaylistWorkflowService workflow;

    public WorkflowController(PlaylistWorkflowService workflow) {
        this.workflow = workflow;
    }

    @PostMapping("/quick-start")
    @Operation(summary = "Create a playlist from seed songs, complete it with recommendations, then play it")
    public ResponseEntity<QuickStartResponse> quickStart(@Valid @RequestBody QuickStartRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workflow.quickStart(request));
    }
}

package rs.parcelis.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import rs.parcelis.dto.ApproveRequest;
import rs.parcelis.dto.CandidateRequest;
import rs.parcelis.dto.CaseFileRequest;
import rs.parcelis.dto.CaseFileResponse;
import rs.parcelis.dto.CaseFileSummary;
import rs.parcelis.dto.ReturnForChangesRequest;
import rs.parcelis.security.CurrentUser;
import rs.parcelis.service.CaseFileService;

@RestController
@RequestMapping("/api/case-files")
public class CaseFileController {
    private final CaseFileService caseFileService;

    public CaseFileController(CaseFileService caseFileService) {
        this.caseFileService = caseFileService;
    }

    @GetMapping
    public List<CaseFileSummary> findAll() {
        return caseFileService.findAll();
    }

    @GetMapping("/{id}")
    public CaseFileResponse findById(@PathVariable Long id) {
        return caseFileService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CaseFileResponse create(@Valid @RequestBody CaseFileRequest request, @AuthenticationPrincipal Jwt token) {
        return caseFileService.create(request, CurrentUser.from(token));
    }

    @PutMapping("/{id}")
    public CaseFileResponse update(@PathVariable Long id, @Valid @RequestBody CaseFileRequest request,
            @AuthenticationPrincipal Jwt token) {
        return caseFileService.update(id, request, CurrentUser.from(token));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Jwt token) {
        caseFileService.delete(id, CurrentUser.from(token));
    }

    @PostMapping("/{id}/candidates")
    public CaseFileResponse addCandidate(@PathVariable Long id, @Valid @RequestBody CandidateRequest request,
            @AuthenticationPrincipal Jwt token) {
        return caseFileService.addCandidate(id, request.locationId(), CurrentUser.from(token));
    }

    @DeleteMapping("/{id}/candidates/{locationId}")
    public CaseFileResponse removeCandidate(@PathVariable Long id, @PathVariable Long locationId,
            @AuthenticationPrincipal Jwt token) {
        return caseFileService.removeCandidate(id, locationId, CurrentUser.from(token));
    }

    @PostMapping("/{id}/send-to-review")
    public CaseFileResponse sendToReview(@PathVariable Long id, @AuthenticationPrincipal Jwt token) {
        return caseFileService.sendToReview(id, CurrentUser.from(token));
    }

    @PostMapping("/{id}/approve")
    public CaseFileResponse approve(@PathVariable Long id, @Valid @RequestBody ApproveRequest request,
            @AuthenticationPrincipal Jwt token) {
        return caseFileService.approve(id, request.comment(), CurrentUser.from(token));
    }

    @PostMapping("/{id}/return-for-changes")
    public CaseFileResponse returnForChanges(@PathVariable Long id, @Valid @RequestBody ReturnForChangesRequest request,
            @AuthenticationPrincipal Jwt token) {
        return caseFileService.returnForChanges(id, request.comment(), CurrentUser.from(token));
    }
}

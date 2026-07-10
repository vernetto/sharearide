package com.sharearide.alert;

import com.sharearide.alert.dto.CreateSavedSearchAlertRequest;
import com.sharearide.alert.dto.SavedSearchAlertResponse;
import com.sharearide.alert.dto.UpdateSavedSearchAlertRequest;
import com.sharearide.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SavedSearchAlertController {

    private final SavedSearchAlertService savedSearchAlertService;

    public SavedSearchAlertController(SavedSearchAlertService savedSearchAlertService) {
        this.savedSearchAlertService = savedSearchAlertService;
    }

    @PostMapping("/api/communities/{communityId}/alerts")
    public SavedSearchAlertResponse create(
            @CurrentUser UUID userId,
            @PathVariable UUID communityId,
            @Valid @RequestBody CreateSavedSearchAlertRequest request) {
        return savedSearchAlertService.create(userId, communityId, request);
    }

    @GetMapping("/api/alerts/mine")
    public List<SavedSearchAlertResponse> mine(@CurrentUser UUID userId) {
        return savedSearchAlertService.listMine(userId);
    }

    @PatchMapping("/api/alerts/{id}")
    public SavedSearchAlertResponse update(
            @CurrentUser UUID userId, @PathVariable UUID id, @Valid @RequestBody UpdateSavedSearchAlertRequest request) {
        return savedSearchAlertService.update(userId, id, request);
    }

    @DeleteMapping("/api/alerts/{id}")
    public void delete(@CurrentUser UUID userId, @PathVariable UUID id) {
        savedSearchAlertService.delete(userId, id);
    }
}

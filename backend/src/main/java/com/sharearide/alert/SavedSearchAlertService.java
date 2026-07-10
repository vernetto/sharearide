package com.sharearide.alert;

import com.sharearide.alert.dto.CreateSavedSearchAlertRequest;
import com.sharearide.alert.dto.SavedSearchAlertResponse;
import com.sharearide.alert.dto.UpdateSavedSearchAlertRequest;
import com.sharearide.city.City;
import com.sharearide.city.CityRepository;
import com.sharearide.common.exception.ForbiddenException;
import com.sharearide.common.exception.NotFoundException;
import com.sharearide.community.CommunityMembershipRepository;
import com.sharearide.community.CommunityRepository;
import com.sharearide.user.UserRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SavedSearchAlertService {

    private final SavedSearchAlertRepository savedSearchAlertRepository;
    private final CommunityRepository communityRepository;
    private final CommunityMembershipRepository membershipRepository;
    private final CityRepository cityRepository;
    private final UserRepository userRepository;

    public SavedSearchAlertService(
            SavedSearchAlertRepository savedSearchAlertRepository,
            CommunityRepository communityRepository,
            CommunityMembershipRepository membershipRepository,
            CityRepository cityRepository,
            UserRepository userRepository) {
        this.savedSearchAlertRepository = savedSearchAlertRepository;
        this.communityRepository = communityRepository;
        this.membershipRepository = membershipRepository;
        this.cityRepository = cityRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public SavedSearchAlertResponse create(UUID userId, UUID communityId, CreateSavedSearchAlertRequest request) {
        if (!membershipRepository.existsByCommunityIdAndUserId(communityId, userId)) {
            throw new ForbiddenException("You must be a member of this community");
        }

        SavedSearchAlert alert = new SavedSearchAlert();
        alert.setUser(userRepository.getReferenceById(userId));
        alert.setCommunity(communityRepository.getReferenceById(communityId));
        alert.setOriginCity(request.originCityId() != null ? requireCity(request.originCityId()) : null);
        alert.setDestinationCity(request.destinationCityId() != null ? requireCity(request.destinationCityId()) : null);
        alert.setRideDate(request.rideDate());
        alert = savedSearchAlertRepository.save(alert);

        return SavedSearchAlertResponse.from(alert);
    }

    @Transactional(readOnly = true)
    public List<SavedSearchAlertResponse> listMine(UUID userId) {
        return savedSearchAlertRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(SavedSearchAlertResponse::from)
                .toList();
    }

    @Transactional
    public SavedSearchAlertResponse update(UUID userId, UUID alertId, UpdateSavedSearchAlertRequest request) {
        SavedSearchAlert alert = requireOwnedAlert(userId, alertId);
        if (request.active() != null) {
            alert.setActive(request.active());
        }
        return SavedSearchAlertResponse.from(savedSearchAlertRepository.save(alert));
    }

    @Transactional
    public void delete(UUID userId, UUID alertId) {
        SavedSearchAlert alert = requireOwnedAlert(userId, alertId);
        savedSearchAlertRepository.delete(alert);
    }

    private SavedSearchAlert requireOwnedAlert(UUID userId, UUID alertId) {
        SavedSearchAlert alert = savedSearchAlertRepository
                .findById(alertId)
                .orElseThrow(() -> new NotFoundException("Alert not found"));
        if (!alert.getUser().getId().equals(userId)) {
            throw new ForbiddenException("This alert does not belong to you");
        }
        return alert;
    }

    private City requireCity(UUID cityId) {
        return cityRepository.findById(cityId).orElseThrow(() -> new NotFoundException("City not found"));
    }
}

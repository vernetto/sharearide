package com.sharearide.alert.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Any field left null means "any" for that criterion (e.g. null date matches every date). */
public record CreateSavedSearchAlertRequest(UUID originCityId, UUID destinationCityId, LocalDate rideDate) {}

package com.courseregdiu.registration.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class ReassignSectionRequest {

    @NotNull(message = "Registration item ID is required.")
    private UUID itemId;

    @NotNull(message = "New section ID is required.")
    private UUID newSectionId;

    public UUID getItemId() { return itemId; }
    public void setItemId(UUID itemId) { this.itemId = itemId; }
    public UUID getNewSectionId() { return newSectionId; }
    public void setNewSectionId(UUID newSectionId) { this.newSectionId = newSectionId; }
}

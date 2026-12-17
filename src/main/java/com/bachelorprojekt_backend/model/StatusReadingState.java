package com.bachelorprojekt_backend.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/*
* TODO: Gør state generel og lade den blive arvet af specifikke enhedstyper, som digital door
* */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class StatusReadingState {
    private Integer batteryLevel;
    private Boolean locked;
    private Boolean doorOpen;
    private Boolean isOnline;
}

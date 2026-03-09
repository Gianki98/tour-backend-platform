package com.odissey.tour.model.dto.request;

import lombok.Getter;

@Getter
public class RatingRequest {
    private int tourId;
    private int rate;
    private double avg;
}

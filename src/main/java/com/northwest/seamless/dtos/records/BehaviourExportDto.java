package com.northwest.seamless.dtos.records;

import lombok.Builder;

@Builder 
public record BehaviourExportDto(
        String coreValue,
        int weight,
        int staffRating,
        int reviewerRating
) {

}

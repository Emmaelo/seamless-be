package com.northwest.seamless.dtos.records;


import lombok.Builder;


@Builder 
public record ObjectiveExportDto(
        String title,
        String description,
        int weight,
        int staffRating,
        int reviewerRating

) {

}

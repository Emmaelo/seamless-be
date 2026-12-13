package com.northwest.seamless.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor 
@NoArgsConstructor 
public class DocumentResponse {
    private int id;
    private byte[] document;
    private String documentName;
    private String contentType;

}

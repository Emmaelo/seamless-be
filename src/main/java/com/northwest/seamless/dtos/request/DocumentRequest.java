package com.northwest.seamless.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor
@AllArgsConstructor 
public class DocumentRequest {
     private String fileKey;  
    private String documentName;

}

package com.northwest.seamless.dtos.request;

import org.springframework.web.multipart.MultipartFile;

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

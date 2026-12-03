package com.northwest.seamless.entity.hris;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Documents {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false, updatable = false)
    private int id;

    @Lob
    @Column(name = "document", columnDefinition = "LONGBLOB")
    private byte[] document;
    private String documentName;
    private String contentType;
    private String staffId;

     @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_entity_id", nullable = false)
    private EmployeeEntity employeeEntity;
   

}

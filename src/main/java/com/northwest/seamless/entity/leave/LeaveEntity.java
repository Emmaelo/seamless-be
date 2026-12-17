package com.northwest.seamless.entity.leave;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Builder;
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
public class LeaveEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String staffId;
    private String leaveName;
    private int duration;
    private LocalDate startDate;
    private LocalDate endDate;
    private String relieverId;
    private String lineManagerId;
    private String relieverName;
    private String lineManagerName;
    private String name;

    @Builder.Default
    private Boolean relieverAccepted = null;

    @Builder.Default
    private Boolean lineManagerApproved = null;

    @Builder.Default
    private Boolean approved = null;
    private String year;

    @Lob
    @Column(name = "handover", columnDefinition = "LONGBLOB")
    private byte[] handover;
    private String handoverDocumentName;
    private String contentType;

}

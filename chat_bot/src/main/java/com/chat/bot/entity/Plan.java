package com.chat.bot.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "plan", schema = "atmanirbhar")
@IdClass(PlanId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Plan {

    @Id
    @Column(name = "plan_code")
    private Long planCode;

    @Id
    @Column(name = "plan_version")
    private Integer planVersion;

    @Id
    @Column(name = "plan_status_id")
    private Integer planStatusId;

    @Id
    @Column(name = "local_body_code")
    private Integer localBodyCode;

    @Column(name = "project_name")
    private String projectName;

    @Column(name = "project_code")
    private String projectCode;

    @Column(name = "local_body_type_code")
    private Integer localBodyTypeCode;

    @Column(name = "state_code")
    private Integer stateCode;

    @Column(name = "fin_year")
    private String finYear;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_by")
    private Integer createdBy;

    @Column(name = "created_on")
    private LocalDateTime createdOn;

    @Column(name = "updated_by")
    private Integer updatedBy;

    @Column(name = "updated_on")
    private LocalDateTime updatedOn;
}

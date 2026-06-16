package com.chat.bot.entity;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanId implements Serializable {
    private Long planCode;
    private Integer planVersion;
    private Integer planStatusId;
    private Integer localBodyCode;
}

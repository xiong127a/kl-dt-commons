package com.zb.kl.kldtmetadata.a2a.domain.entity;

import lombok.*;

import javax.validation.constraints.NotNull;

/**
 * 
 */
@ToString
@EqualsAndHashCode(callSuper = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskQueryParams extends TaskIdParams {
    @NotNull
    private Integer historyLength;
}

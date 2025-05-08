package com.zb.kl.kldtmetadata.a2a.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * 
 */
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskIdParams {
    @NotBlank
    private String id;
    private Map<String, Object> metadata;
}

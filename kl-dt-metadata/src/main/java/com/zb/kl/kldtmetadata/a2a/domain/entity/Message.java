package com.zb.kl.kldtmetadata.a2a.domain.entity;

import com.zb.kl.kldtmetadata.a2a.domain.Nullable;
import lombok.*;
import org.apache.ibatis.type.Alias;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 
 */
@Alias("Message2")
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class Message implements Serializable {
    @Valid
    @NotNull
    private Role role;
    @Valid
    @NotNull
    @NotEmpty
    private List<Part> parts;
    @Nullable
    private Map<String, Object> metadata;

}

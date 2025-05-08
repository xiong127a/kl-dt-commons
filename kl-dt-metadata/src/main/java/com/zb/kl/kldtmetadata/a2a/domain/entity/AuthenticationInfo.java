package com.zb.kl.kldtmetadata.a2a.domain.entity;

import com.zb.kl.kldtmetadata.a2a.domain.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 
 */
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Data
public class AuthenticationInfo implements Serializable {

    //    model_config = ConfigDict(extra="allow")
    @NotEmpty
    private List<String> schemes;
    @Nullable
    private String credentials;

}

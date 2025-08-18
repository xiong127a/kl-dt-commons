package com.zb.kl.kldtppp.entity.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

/**
 * @Author: wyt
 * @CreateTime: 2025-08-11  14:28
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmbeddingParam {
    String baseUrl;
    String apiPath;
    String model;
    String apiKey;
    int dim;
}

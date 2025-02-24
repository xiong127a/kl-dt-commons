package com.zb.kl.kldtcommons.entity.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author wyt
 * @description TODO
 * @date 2023/10/19 18:04
 */
@Data
@Accessors(chain = true)
public class MinIoUploadResDTO implements Serializable {

    private static final long serialVersionUID = 475040120689218785L;
    private String minFileName;
    private String minFileUrl;
    private String contentType;

    public MinIoUploadResDTO(){}
    public MinIoUploadResDTO(String minFileName, String minFileUrl) {
        this.minFileName = minFileName;
        this.minFileUrl = minFileUrl;
    }

    public MinIoUploadResDTO(String minFileName, String minFileUrl,String contentType) {
        this.minFileName = minFileName;
        this.minFileUrl = minFileUrl;
        this.contentType = contentType;
    }
}

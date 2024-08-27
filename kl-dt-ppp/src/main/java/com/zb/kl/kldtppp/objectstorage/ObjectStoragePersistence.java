package com.zb.kl.kldtppp.objectstorage;

import com.zb.kl.kldtppp.entity.dto.ObjectStorageSaveDto;

/**
 * @date 2024/8/26 11:53
 * @author chenghuikang
 * @version 1.0
 * @description 非结构化数据存储接口 （文本、音频、图片、视频等）
 **/
public interface ObjectStoragePersistence {
    String save(ObjectStorageSaveDto saveDto);
}

package com.zb.kl.kldtmetadata.types;

import java.time.LocalDateTime;

/**
 * 时间对象，创建时间、更新时间
 *
 * @author qianyue
 * @since 2024-09-20
 */
public interface ITimeObject {

    void setCreateTime(LocalDateTime createTime);

    LocalDateTime getCreateTime();

    void setUpdateTime(LocalDateTime updateTime);

    LocalDateTime getUpdateTime();
}

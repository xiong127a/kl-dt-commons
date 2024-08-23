package com.zb.kl.kldtppp.graphdb;

import com.zb.kl.kldtcommons.utils.response.Response;

/**
 * 图数据库操作
 */
public abstract class GraphDBOperations {

    /**
     * 创建能力中心
     * @param sql
     * @return
     */
    public abstract Response createAbilityCenter(String sql);

    public abstract Response delete(String sql, Object... params);

    public abstract Response update(String sql, Object... params);


}

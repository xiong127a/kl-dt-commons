package com.zb.kl.kldtppp.tsdb;

import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtppp.entity.dto.TSDBMultiAspectQueryDto;
import com.zb.kl.kldtppp.entity.dto.TSDBSaveDto;
import com.zb.kl.kldtppp.entity.dto.TSDBSingleAspectQueryDto;

/**
 * @date 2024/8/23 14:57
 * @author chenghuikang
 * @version 1.0
 * @description TSDB CURD接口(实体-时序类型面属性持久化接口)
 **/
public interface TSDBPersistence {

    /**
     *  {
     *     "metric": "sys.cpu.nice", // value = entityCdoe#entityPropCode#aspectAttrCode
     *     "timestamp": 1346846405,
     *     "value": "197A",
     *     "tags": {
     *         "abilityCode": "entityPropCode"
     *     }
     *  }
     *
     * @param tsdbSaveDto
     * @return
     */
    boolean save(TSDBSaveDto<?, ?> tsdbSaveDto);

    DataSet get(TSDBSingleAspectQueryDto tsdbSingleAspectQueryDto);

    DataSet get(TSDBMultiAspectQueryDto tsdbMultiAspectQueryDto);
}

package com.zb.kl.kldtppp.tsdb;

import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtppp.entity.dto.TSDBQueryDto;
import com.zb.kl.kldtppp.entity.dto.TSDBSaveDto;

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
    boolean save(TSDBSaveDto tsdbSaveDto);

    /**
     *  {
     *     "start": 1346846400,
     *     "end": 1346848401,
     *     "queries": [
     *         {
     *             "metric": "sys.cpu.nice", // value = entityCode#entityPropCode#aspectAttrCode
     *             "tags": {
     *                 "host": "web01",
     *                 "dc": "lga"
     *             }
     *         }
     *     ]
     *   }
     *
     * @param start
     * @param end
     * @param abilityCode
     * @param entityCode
     * @param entityPropCode
     * @param aspectAttrDefinition
     * @return
     */
//    DataSet get(long start, long end, String abilityCode, String entityCode, String entityPropCode, PropertyDefinition aspectAttrDefinition);

    DataSet get(TSDBQueryDto tsdbQueryDto);
}

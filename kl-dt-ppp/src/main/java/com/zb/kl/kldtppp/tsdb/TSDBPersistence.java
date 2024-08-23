package com.zb.kl.kldtppp.tsdb;

import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;

/**
 * @date 2024/8/23 14:57
 * @author chenghuikang
 * @version 1.0
 * @description TSDB CURD接口(实体-时序类型面属性持久化接口)
 **/
public interface TSDBPersistence {

    boolean save(String entityCode, String entityPropCode, String aspectAttrCode, IBasicType propertyValue, long utcMillis);




}

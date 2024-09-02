package com.zb.kl.kldtmetadata.types;

/**
 * .
 *
 * @author qianyue
 * @since 2024-09-02
 */
public interface IOriginObject {

    OriginType getOriginType();

    void setOriginType(OriginType originType);

    String getOriginCode();
    void setOriginCode(String originCode);
}

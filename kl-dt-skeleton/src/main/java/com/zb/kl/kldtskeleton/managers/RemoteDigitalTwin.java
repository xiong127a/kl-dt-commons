package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.handlers.AbstractServiceHandler;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

/**
 * @date 2024/5/17 18:08
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Slf4j
@EqualsAndHashCode(callSuper = true)
public class RemoteDigitalTwin extends DigitalTwin {
    static final String ADD_TWIN_ENTITY_SERVICE = "addTwinEntity";
    //TODO
//    private final RemoteServiceHandler remoteServiceHandler = new RemoteServiceHandler();
    private AbstractServiceHandler remoteServiceHandler;

    private String entityCode;

    public String getEntityCode() {
        return entityCode;
    }

    public void setEntityCode(String entityCode) {
        this.entityCode = entityCode;
    }

    @Override
    public DataSet executeService(String serviceCode, KVCollection params) throws Exception {

        //check environment
        /*boolean isAddEntityReq = StringUtils.equals(ADD_TWIN_ENTITY_SERVICE, serviceCode);
        if (!isAddEntityReq) {
            if (!ThreadLocalUtil.isDigitalTwinInfoIntact()) {

                throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Execute base environment is not intact[" + ThreadLocalUtil.print() + "]");
            }

        } else {

            if (!ThreadLocalUtil.isIntact()) {
                throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Execute environment is not intact[" + ThreadLocalUtil.print() + "]");
            }
        }*/
       /* LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                .abilityCode(getAbilityCode())
                .build();*/

        //try(DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo,this)){
        if (null == remoteServiceHandler) {
            try {
                remoteServiceHandler = Class.forName("com.zb.kl.handlers.RemoteServiceHandler")
                        .asSubclass(AbstractServiceHandler.class).getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                log.error("Init RemoteServiceHandler instance error", e);

                throw CommonException.error(String.format("Init RemoteServiceHandler instance error. Error reason is [%s]", e.getMessage()));
            }
        }

        remoteServiceHandler.setServiceName(serviceCode);

        params = getKvCollection(serviceCode, params);

        return remoteServiceHandler.processService(this, params);
        //}
    }
}

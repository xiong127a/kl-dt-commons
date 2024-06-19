package com.zb.kl.kldtcommons.managers;

import com.zb.kl.kldtcommons.handlers.RemoteServiceHandler;
import com.zb.kl.kldtcommons.skeleton.DigitalTwin;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import lombok.EqualsAndHashCode;

/**
 * @date 2024/5/17 18:08
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@EqualsAndHashCode(callSuper = true)
public class RemoteDigitalTwin extends DigitalTwin {
    static final String ADD_TWIN_ENTITY_SERVICE = "addTwinEntity";
    private final RemoteServiceHandler remoteServiceHandler = new RemoteServiceHandler();

    private String entityCode;

    public String getEntityCode() {
        return entityCode;
    }

    public void setEntityCode(String entityCode) {
        this.entityCode = entityCode;
    }

    @Override
    public DataSet executeService(String serviceName, KVCollection params) throws Exception {

        //check environment
        /*boolean isAddEntityReq = StringUtils.equals(ADD_TWIN_ENTITY_SERVICE, serviceName);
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
                .abilityCenterCode(getAbilityCenterCode())
                .build();*/

        //try(DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo,this)){
        remoteServiceHandler.setServiceName(serviceName);

        params = getKvCollection(serviceName, params);

        return remoteServiceHandler.processService(this, params);
        //}
    }
}

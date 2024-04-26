package com.zb.kl.kldtcommons.skeleton;

import com.zb.kl.kldtcommons.metadata.ServiceDefinition;
import com.zb.kl.kldtcommons.metadata.ResourceDefinition;
import com.zb.kl.kldtcommons.service.IServiceProvider;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.ModelType;

public class ResourceModel extends BaseSkeleton implements IServiceProvider{

    @Override
    public void initializeEntity() {

    }

    @Override
    public void cleanupEntity() {


    }

    @Override
    public ModelType getModelType() {

        return ModelType.Resource;
    }

    @Override
    public String getName() {


      return null;
    }

    @Override
    public DataSet executeService(String serviceName, KVCollection params) throws Exception {


      return null;
    }

    @Override
    public ServiceDefinition getServiceDefinition(String name) {

      return null;

    }

    public static ResourceModel fromDocument(ResourceDefinition define) throws Exception {

      if (null == define) {

        return null;
      }

      return null;




    }
}

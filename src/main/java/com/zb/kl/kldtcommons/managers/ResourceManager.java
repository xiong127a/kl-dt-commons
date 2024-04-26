package com.zb.kl.kldtcommons.managers;


import com.zb.kl.kldtcommons.metadata.ResourceDefinition;
import com.zb.kl.kldtcommons.skeleton.ResourceModel;

/**
 *
 *
 *
 * @author wangxy
 * @since 2024-04-24
 */
public final class ResourceManager extends BaseManager<ResourceModel, ResourceDefinition> {


  private enum Singleton {

    INSTANCE;

    private ResourceManager singleton = new ResourceManager();

    public ResourceManager getInstance() {

      return singleton;
    }
  }

  public static ResourceManager getInstance() {

    return Singleton.INSTANCE.getInstance();
  }

  @Override
  public ResourceModel fromDocument(ResourceDefinition definition) throws Exception{

    if (null == definition) {

      throw new Exception("Invalid document for create ResourceModel. document can't be null.");
    }

    return ResourceModel.fromDocument(definition);
  }

}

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
  public ResourceModel fromDocument(ResourceDefinition definition) {

    throw new UnsupportedOperationException();
  }
  
  @Override
  public void createEntityReally(ResourceModel entity) throws Exception {

    throw new UnsupportedOperationException();
  }

  @Override
  public void preCreateEntityReally(ResourceModel entity) throws Exception {


    throw new UnsupportedOperationException();
  }

  @Override
  public ResourceModel getEntityReally(ResourceModel baseSkeleton) {

    throw new UnsupportedOperationException();
  }

  @Override
  public void deleteEntityReally(ResourceModel baseSkeleton) {

    throw new UnsupportedOperationException();
  }

  @Override
  public void updateEntityReally(ResourceModel baseSkeleton) {

    throw new UnsupportedOperationException();
  }

  @Override
  public boolean hasEntityReally(ResourceModel baseSkeleton) {

    throw new UnsupportedOperationException();
  }

  @Override
  public void replaceEntityReally(ResourceModel entity) throws Exception {

    throw new UnsupportedOperationException();
  }

  @Override
  public ResourceModel getPreEntityReally(ResourceModel baseSkeleton) {

    throw new UnsupportedOperationException();
  }










}

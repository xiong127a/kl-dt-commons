package com.zb.kl.kldtcommons.metadata;

import com.zb.kl.kldtcommons.types.ModelType;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

/**
 * 数字模型定义
 *
 * @author qianyue
 * @since 2024-01-09
 */
@Data
public class BaseModelDocument extends BaseDocument {

//  private Long entity_id;
//
//  private String className;
//
//  private String implementedShapes;
//
//  private String baseTemplate;
//
//  private String owner;
//
//  private Boolean isSystem;


  protected List<PropertyDocument> properties = new ArrayList<>();

  protected List<ServiceDocument> serviceDocuments = new ArrayList<>();

  protected List<ServiceImplementationDocument> serviceImplementationDocuments = new ArrayList<>();


  @Override
  public ModelType getType() {
    return null;
  }

}

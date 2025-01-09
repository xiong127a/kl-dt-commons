package com.zb.kl.kldtcommons.jdbckl;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * 数据源配置
 * @author wyt
 */
@Data
public class DataSourceConf {

  /**
   * 是否禁用jdbc插件自动初始化
   */
  private boolean disabled = false;
  /**
   * 打印sql
   */
  private boolean logSql = false;
  /**
   * 是否为主数据源
   */
  private boolean primary = false;
  /**
   * 多数据源名称
   */
  private String[] multi;
  /**
   * 驱动
   */
  private String driverClassName;
  /**
   * 连接串
   */
  private String url;
  /**
   * 用户名
   */
  private String username;
  /**
   * 密码
   */
  private String password;
  /**
   * 数据源实现
   */
  private String type;
  /**
   * 数据源代称
   */
  private String alias;

  /**
   * 项目启动初始化脚本
   */
  private String[] initScripts;

  /**
   * 校验合法
   *
   * @return conf
   */
  public DataSourceConf validate() {
    notNull(driverClassName, "driverClassName cannot be null");
    notNull(url, "url cannot be null");
//    notNull(username, "username cannot be null");
    return this;
  }

  public void notNull(String obj, String msg){
    if (obj == null) {
      throw new RuntimeException(msg);
    }
  }

  /**
   * 数据源类型
   */
  public enum TYPE {
    /**
     * hikari
     */
    HIKARI
  }

}

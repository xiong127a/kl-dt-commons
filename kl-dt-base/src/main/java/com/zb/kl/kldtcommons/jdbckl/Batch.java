package com.zb.kl.kldtcommons.jdbckl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 批处理
 *
 * @author wyt
 */

public class Batch {

  private final Connection connection;
  private final Map<String, PreparedStatement> psts;

  private Statement statement;

  private Batch(String dataSourceName) {
    this(KLJdbc.getConnection(dataSourceName));
  }

  private Batch(Connection connection) {
    this.connection = connection;
    this.psts = new HashMap<>(4);
  }

  /**
   * 开启batch
   *
   * @return batch
   */
  public static Batch use() {
    return use(KLJdbc.currentUse());
  }

  /**
   * 开启指定数据源batch
   *
   * @param dataSourceName 数据源名称
   * @return batch
   */
  public static Batch use(String dataSourceName) {
    Batch batch = new Batch(dataSourceName);
    KLJdbc.startTx(dataSourceName);
    return batch;
  }

  public static Batch use(Connection connection) {
    Batch batch = new Batch(connection);
    KLJdbc.startTx(connection);
    return batch;
  }

  /**
   * 添加sql
   *
   * @param sql sql
   * @return batch
   */
  public Batch addBatch(String sql) {
    try {
      if (statement == null) {
        statement = connection.createStatement();
      }
      statement.addBatch(sql);
      return this;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }


  /**
   * 添加批处理
   *
   * @param sql    sql
   * @param params 参数
   * @return batch
   */
  public Batch addBatch(String sql, Object... params) {
    return addBatch(sql, Arrays.asList(params));
  }

  /**
   * 添加批处理
   *
   * @param sql    sql
   * @param params 参数
   * @return batch
   */
  public synchronized Batch addBatch(String sql, List<Object> params) {
    try {
      PreparedStatement ps = psts.get(sql);
      if (ps == null) {
        ps = connection.prepareStatement(sql);
        psts.put(sql, ps);
      }
      KLJdbc.fillStatement(ps, params);
      ps.addBatch();
      return this;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * 提交
   */
  public void commit() {
    try {
      if (statement != null) {
        statement.executeBatch();
        KLJdbc.close(statement);
      }
      if (!psts.isEmpty()) {
        for (PreparedStatement ps : psts.values()) {
          ps.executeBatch();
          ps.close();
        }
      }
      KLJdbc.closeTx(connection);
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

}

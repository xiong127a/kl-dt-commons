package com.zb.kl.kldtcommons.jdbckl.record;

import com.zb.kl.kldtcommons.jdbckl.Batch;
import com.zb.kl.kldtcommons.jdbckl.KLJdbc;
import com.zb.kl.kldtcommons.jdbckl.handler.ResultSetHandler;
import com.zb.kl.kldtcommons.jdbckl.page.PageKL;
import com.zb.kl.kldtcommons.jdbckl.util.Strings;
import lombok.Data;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * model
 *
 * @author wyt
 */
@Data
public class Entity<T> {

  private static final Map<Class<?>, Entity<?>> CACHED = new ConcurrentHashMap<>(4);
  private static final String SEAT = " ? ";
  private static final String PARAM_STR = " %s = ? ";
  private static final String IN_PARAM_STR = "%s in (%s) ";
  private static final String COMMA = ",";
  private static final String AND = " and ";
  private static final String SET = " set ";
  private static final String INSERT = " insert into %s (%s) values (%s) ";
  private static final String UPDATE = " update ";
  private static final String WHERE = " where 1 = 1 ";
  private static final String DELETE = "delete from ";
  private static final String SELECT = " select * from %s" + WHERE;
  private static final String COUNT = "select count(*) from ";

  private Class<T> type;
  private String table;
  private Property primary;
  private List<Property> properties;
  private String baseQuery;

  private Set<String> columnKeys;

  @SuppressWarnings("unchecked")
  public static <T> Entity<T> parse(Class<T> clazz) {
    return (Entity<T>) CACHED.computeIfAbsent(clazz, k -> parseClass(clazz));
  }

  public static <T> Entity<T> parseClass(Class<T> clazz) {
    Table table = clazz.getAnnotation(Table.class);
    if (table == null) {
      throw new IllegalArgumentException(String.format("@Table is absent in class [%s]", clazz));
    }
    Entity<T> entity = new Entity<>();
    entity.type = clazz;
    entity.table = table.value();
    entity.properties = new LinkedList<>();
    entity.columnKeys = new HashSet<>(8);
    if (entity.table.length() == 0) {
      entity.table = clazz.getSimpleName().toLowerCase();
    }
    parseColumn(clazz, entity);
    if (entity.properties.isEmpty()) {
      throw new IllegalArgumentException(String.format("No @Column is found in class [%s]", clazz));
    }
    entity.baseQuery = String.format(SELECT, entity.table);
    return entity;
  }

  /**
   * 获取该表的排序，使用此方法会校验排序字段
   *
   * @return orderBy
   */
  public OrderBy orderBy() {
    return new OrderBy(this);
  }

  /**
   * 根据主键获取record
   *
   * @param id 主键
   * @return 记录
   */
  public T findById(Object id) {
    return findById(KLJdbc.currentUse(), id);
  }

  /**
   * 根据主键获取records
   *
   * @param ids 主键
   * @return 记录
   */
  public List<T> findByIds(List<?> ids) {
    return findByIds(KLJdbc.currentUse(), ids);
  }

  /**
   * 根据record属性值获取集合
   *
   * @param obj    record
   * @param wheres where for sql
   * @return list
   */
  public List<T> find(T obj, Where... wheres) {
    return find(KLJdbc.currentUse(), obj, wheres);
  }

  /**
   * 根据record属性值获取一个值
   *
   * @param obj    record
   * @param wheres where for sql
   * @return list
   */
  public T findOne(T obj, Where... wheres) {
    return findOne(KLJdbc.currentUse(), obj, wheres);
  }

  /**
   * 根据record属性值获取一个值
   *
   * @param obj     record
   * @param throwEx 是否抛出异常
   * @param wheres  where for sql
   * @return list
   */
  public T findOne(T obj, boolean throwEx, Where... wheres) {
    return findOne(KLJdbc.currentUse(), obj, throwEx, wheres);
  }

  /**
   * 获取所有集合
   *
   * @return list
   */
  public List<T> findAll() {
    return findAll(KLJdbc.currentUse());
  }

  /**
   * 获取分页
   *
   * @param obj    record
   * @param page   分页参数
   * @param wheres where for sql
   * @return list
   */
  public List<T> page(T obj, PageKL<T> page, Where... wheres) {
    return page(KLJdbc.currentUse(), obj, page, wheres);
  }

  /**
   * count
   *
   * @param obj    record
   * @param wheres where for sql
   * @return count
   */
  public int count(T obj, Where... wheres) {
    return count(KLJdbc.currentUse(), obj, wheres);
  }

  /**
   * 修改record
   *
   * @param obj record
   * @return updated
   */
  public int updateById(T obj) {
    return updateById(KLJdbc.currentUse(), obj);
  }

  /**
   * 插入record
   *
   * @param obj record
   * @return updated
   */
  public int insert(T obj) {
    return insert(KLJdbc.currentUse(), obj);
  }

  /**
   * 批量插入
   *
   * @param list 集合
   */
  public void insertBatch(List<T> list) {
    insertBatch(KLJdbc.currentUse(), list);
  }

  /**
   * 根据id删除record
   *
   * @param id 主键
   * @return updated
   */
  public int deleteById(Object id) {
    return deleteById(KLJdbc.currentUse(), id);
  }

  /**
   * 根据ids删除record
   *
   * @param ids 注解列表
   * @return updated
   */
  public int deleteByIds(List<?> ids) {
    return deleteByIds(KLJdbc.currentUse(), ids);
  }

  /**
   * 根据record属性删除
   *
   * @param obj    record
   * @param wheres where for sql
   * @return updated
   */
  public int delete(T obj, Where... wheres) {
    return delete(KLJdbc.currentUse(), obj, wheres);
  }

  /**
   * 根据主键获取record
   *
   * @param dataSourceName 数据源名称
   * @param id             主键
   * @return 记录
   */
  public T findById(String dataSourceName, Object id) {
    return findById(KLJdbc.getConnection(dataSourceName), id);
  }

  /**
   * 根据主键获取records
   *
   * @param dataSourceName 数据源名称
   * @param ids            主键
   * @return 记录
   */
  public List<T> findByIds(String dataSourceName, List<?> ids) {
    return findByIds(KLJdbc.getConnection(dataSourceName), ids);
  }

  /**
   * 根据record属性值获取集合
   *
   * @param dataSourceName 数据源名称
   * @param obj            record
   * @param wheres         where for sql
   * @return list
   */
  public List<T> find(String dataSourceName, T obj, Where... wheres) {
    return find(KLJdbc.getConnection(dataSourceName), obj, wheres);
  }

  /**
   * 根据record属性值获取一个值
   *
   * @param dataSourceName 数据源名称
   * @param obj            record
   * @param wheres         where for sql
   * @return list
   */
  public T findOne(String dataSourceName, T obj, Where... wheres) {
    return findOne(KLJdbc.getConnection(dataSourceName), obj, wheres);
  }

  /**
   * 根据record属性值获取一个值
   *
   * @param dataSourceName 数据源名称
   * @param obj            record
   * @param throwEx        是否抛出异常
   * @param wheres         where for sql
   * @return list
   */
  public T findOne(String dataSourceName, T obj, boolean throwEx, Where... wheres) {
    return findOne(KLJdbc.getConnection(dataSourceName), obj, throwEx, wheres);
  }

  /**
   * 获取所有集合
   *
   * @param dataSourceName 数据源名称
   * @return list
   */
  public List<T> findAll(String dataSourceName) {
    return findAll(KLJdbc.getConnection(dataSourceName));
  }

  /**
   * 获取分页
   *
   * @param dataSourceName 数据源名称
   * @param obj            record
   * @param page           分页参数
   * @param wheres         where for sql
   * @return list
   */
  public List<T> page(String dataSourceName, T obj, PageKL<T> page, Where... wheres) {
    return page(KLJdbc.getConnection(dataSourceName), obj, page, wheres);
  }

  /**
   * count
   *
   * @param dataSourceName 数据源名称
   * @param obj            record
   * @param wheres         where for sql
   * @return count
   */
  public int count(String dataSourceName, T obj, Where... wheres) {
    return count(KLJdbc.getConnection(dataSourceName), obj, wheres);
  }

  /**
   * 修改record
   *
   * @param dataSourceName 数据源名称
   * @param obj            record
   * @return updated
   */
  public int updateById(String dataSourceName, T obj) {
    return updateById(KLJdbc.getConnection(dataSourceName), obj);
  }

  /**
   * 插入record
   *
   * @param dataSourceName 数据源名称
   * @param obj            record
   * @return updated
   */
  public int insert(String dataSourceName, T obj) {
    return insert(KLJdbc.getConnection(dataSourceName), obj);
  }

  /**
   * 批量插入
   *
   * @param dataSourceName 数据源名称
   * @param list           集合
   */
  public void insertBatch(String dataSourceName, List<T> list) {
    insertBatch(KLJdbc.getConnection(dataSourceName), list);
  }

  /**
   * 根据id删除record
   *
   * @param dataSourceName 数据源名称
   * @param id             主键
   * @return updated
   */
  public int deleteById(String dataSourceName, Object id) {
    return deleteById(KLJdbc.getConnection(dataSourceName), id);
  }

  /**
   * 根据ids删除record
   *
   * @param dataSourceName 数据源名称
   * @param ids            注解列表
   * @return updated
   */
  public int deleteByIds(String dataSourceName, List<?> ids) {
    return deleteByIds(KLJdbc.getConnection(dataSourceName), ids);
  }

  /**
   * 根据record属性删除
   *
   * @param dataSourceName 数据源名称
   * @param obj            record
   * @param wheres         where for sql
   * @return updated
   */
  public int delete(String dataSourceName, T obj, Where... wheres) {
    return delete(KLJdbc.getConnection(dataSourceName), obj, wheres);
  }

  /**
   * 根据主键获取record
   *
   * @param conn 数据库连接
   * @param id   主键
   * @return 记录
   */
  public T findById(Connection conn, Object id) {
    String sql = baseQuery + AND + String.format(PARAM_STR, primary.name);
    return KLJdbc.query(conn, sql, ResultSetHandler.beanHandler(type), id);
  }

  /**
   * 根据主键获取records
   *
   * @param conn 数据库连接
   * @param ids  主键
   * @return 记录
   */
  @SuppressWarnings("unchecked")
  public List<T> findByIds(Connection conn, List<?> ids) {
    List<String> list = new ArrayList<>(ids.size());
    ids.forEach(id -> list.add(SEAT));
    String sql =
        baseQuery + AND + String.format(IN_PARAM_STR, primary.name, String.join(COMMA, list));
    return KLJdbc.query(conn, sql, ResultSetHandler.beanListHandler(type), (List<Object>) ids);
  }

  /**
   * 根据record属性值获取集合
   *
   * @param conn   数据库连接
   * @param obj    record
   * @param wheres where for sql
   * @return list
   */
  public List<T> find(Connection conn, T obj, Where... wheres) {
    return page(conn, obj, null, wheres);
  }

  /**
   * 根据record属性值获取一个值
   *
   * @param conn   数据库连接
   * @param obj    record
   * @param wheres where for sql
   * @return list
   */
  public T findOne(Connection conn, T obj, Where... wheres) {
    return findOne(conn, obj, true, wheres);
  }

  /**
   * 根据record属性值获取一个值
   *
   * @param conn    数据库连接
   * @param obj     record
   * @param throwEx 是否抛出异常
   * @param wheres  where for sql
   * @return list
   */
  public T findOne(Connection conn, T obj, boolean throwEx, Where... wheres) {
    List<T> list = find(conn, obj, wheres);
    int size = list.size();
    if (size == 0) {
      return null;
    } else {
      if (size > 1 && throwEx) {
        throw new RuntimeException("expect one but found " + size);
      }
      return list.get(0);
    }
  }

  /**
   * 获取所有集合
   *
   * @param conn 数据库连接
   * @return list
   */
  public List<T> findAll(Connection conn) {
    return KLJdbc.query(conn, baseQuery, ResultSetHandler.beanListHandler(type));
  }

  /**
   * 获取分页
   *
   * @param conn   数据库连接
   * @param obj    record
   * @param page   分页参数
   * @param wheres where for sql
   * @return list
   */
  public List<T> page(Connection conn, T obj, PageKL<T> page, Where... wheres) {
    List<Object> params = new LinkedList<>();
    StringBuilder sb = new StringBuilder(baseQuery);
    margeWhere(this, obj, sb, params, wheres);
    if (page != null) {
      params.add(page);
    }
    return KLJdbc.query(conn, sb.toString(), ResultSetHandler.beanListHandler(type), params);
  }

  /**
   * count
   *
   * @param conn   数据库连接
   * @param obj    record
   * @param wheres where for sql
   * @return count
   */
  public int count(Connection conn, T obj, Where... wheres) {
    StringBuilder sb = new StringBuilder(COUNT).append(table).append(WHERE);
    List<Object> params = new LinkedList<>();
    margeWhere(this, obj, sb, params, wheres);
    return KLJdbc.query(conn, sb.toString(), ResultSetHandler.intHandler(), params);
  }

  /**
   * 修改record
   *
   * @param conn 数据库连接
   * @param obj  record
   * @return updated
   */
  public int updateById(Connection conn, T obj) {
    List<Object> params = new LinkedList<>();
    try {
      StringBuilder sb = new StringBuilder(UPDATE).append(table).append(SET);
      for (Property property : properties) {
        Object value = property.field.get(obj);
        if (!property.pk && value != null) {
          sb.append(String.format(PARAM_STR, property.name)).append(COMMA);
          params.add(value);
        }
      }
      sb.deleteCharAt(sb.length() - 1);
      params.add(primary.field.get(obj));
      sb.append(WHERE).append(AND).append(String.format(PARAM_STR, primary.name));
      return KLJdbc.update(conn, sb.toString(), params);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * 插入record
   *
   * @param conn 数据库连接
   * @param obj  record
   * @return updated
   */
  public int insert(Connection conn, T obj) {
    List<Object> params = new LinkedList<>();
    try {
      String sql = formatInsertSql(this, obj, params);
      if (primary != null && canConvert(primary.type)) {
        int id = KLJdbc.update(conn, sql, params, KLJdbc.isAutoCommit(conn), true);
        convert(obj, primary, id);
        return id;
      }
      return KLJdbc.update(conn, sql, params);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * 批量插入
   *
   * @param conn 数据库连接
   * @param list 集合
   */
  public void insertBatch(Connection conn, List<T> list) {
    if (list == null || list.isEmpty()) {
      return;
    }
    try {
      Batch batch = Batch.use(conn);
      for (T obj : list) {
        List<Object> params = new LinkedList<>();
        String sql = formatInsertSql(this, obj, params);
        batch.addBatch(sql, params);
      }
      batch.commit();
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * 根据id删除record
   *
   * @param conn 数据库连接
   * @param id   主键
   * @return updated
   */
  public int deleteById(Connection conn, Object id) {
    String sql = DELETE + table + WHERE + AND + String.format(PARAM_STR, primary.name);
    return KLJdbc.update(conn, sql, id);
  }

  /**
   * 根据ids删除record
   *
   * @param conn 数据库连接
   * @param ids  注解列表
   * @return updated
   */
  @SuppressWarnings("unchecked")
  public int deleteByIds(Connection conn, List<?> ids) {
    List<String> list = new ArrayList<>(ids.size());
    ids.forEach(id -> list.add(SEAT));
    String sql = DELETE + table + WHERE + AND + String.format(IN_PARAM_STR, primary.name,
        String.join(COMMA, list));
    return KLJdbc.update(conn, sql, (List<Object>) ids);
  }

  /**
   * 根据record属性删除
   *
   * @param conn   数据库连接
   * @param obj    record
   * @param wheres where for sql
   * @return updated
   */
  public int delete(Connection conn, T obj, Where... wheres) {
    StringBuilder sb = new StringBuilder(DELETE).append(table).append(WHERE);
    List<Object> params = new LinkedList<>();
    margeWhere(this, obj, sb, params, wheres);
    return KLJdbc.update(conn, sb.toString(), params);
  }

  private static String formatInsertSql(Entity<?> entity, Object obj, List<Object> params)
      throws IllegalAccessException {
    StringBuilder fields = new StringBuilder();
    StringBuilder values = new StringBuilder();
    for (Property property : entity.properties) {
      Object value = property.field.get(obj);
      if (value != null) {
        fields.append(property.name).append(COMMA);
        values.append(SEAT).append(COMMA);
        params.add(value);
      }
    }
    fields.deleteCharAt(fields.length() - 1);
    values.deleteCharAt(values.length() - 1);
    return String.format(INSERT, entity.table, fields.toString(), values.toString());
  }

  private static void margeWhere(Entity<?> entity, Object obj, StringBuilder sb,
      List<Object> params, Where... wheres) {
    try {
      for (Property property : entity.properties) {
        Object value = property.field.get(obj);
        if (value != null) {
          sb.append(AND).append(String.format(PARAM_STR, property.name));
          params.add(value);
        }
      }
      if (wheres != null && wheres.length > 0) {
        for (Where where : wheres) {
          if (!Strings.hasText(where.getSql())) {
            continue;
          }
          sb.append(AND).append(where.getSql());
          if (where.getParam() != null) {
            params.add(where.getParam());
          }
        }
      }
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }


  private static boolean canConvert(Class<?> type) {
    return type == int.class || type == long.class || type == Integer.class || type == Long.class;
  }

  private static void convert(Object obj, Property property, int id) throws IllegalAccessException {
    if (id == -1) {
      return;
    }
    Object value = id;
    if (property.type == long.class || property.type == Long.class) {
      value = (long) id;
    }
    property.field.setAccessible(true);
    property.field.set(obj, value);
  }

  private static void parseColumn(Class<?> clazz, Entity<?> entity) {
    for (Field field : clazz.getDeclaredFields()) {
      Column column = field.getAnnotation(Column.class);
      if (column == null) {
        continue;
      }
      Property property = new Property();
      property.name = column.value();
      if (property.name.length() == 0) {
        property.name = field.getName().toLowerCase();
      }
      field.setAccessible(true);
      property.field = field;
      property.pk = column.pk();
      property.type = field.getType();
      entity.properties.add(property);
      if (property.pk) {
        entity.primary = property;
      }
      entity.columnKeys.add(property.name);
    }
  }

  public static class Property {

    String name;
    Class<?> type;
    Field field;
    boolean pk;
  }
}

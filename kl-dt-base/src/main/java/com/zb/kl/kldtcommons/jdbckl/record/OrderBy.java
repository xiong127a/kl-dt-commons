package com.zb.kl.kldtcommons.jdbckl.record;

import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class OrderBy {

  private static final ThreadLocal<OrderBy> LOCAL = new ThreadLocal<>();


  private final Entity<?> entity;

  private List<Order> orders = new ArrayList<>();

  public OrderBy() {
    this(null);
  }

  @Data
  @Accessors(chain = true)
  public static class Order {

    private boolean desc;
    private List<String> columns = new ArrayList<>();

    @Override
    public String toString() {
      StringBuilder sb = new StringBuilder();
      if (desc) {
        sb.append("desc ");
      } else {
        sb.append("asc ");
      }
      sb.append(columns);
      return sb.toString();
    }
  }

  public OrderBy asc(String... columns) {
    if (columns == null) {
      return this;
    }
    Order order = new Order().setDesc(false);
    for (String column : columns) {
      order.getColumns().add(column);
    }
    orders.add(order);
    return this;
  }

  public OrderBy desc(String... columns) {
    if (columns == null) {
      return this;
    }
    Order order = new Order().setDesc(true);
    for (String column : columns) {
      order.getColumns().add(column);
    }
    orders.add(order);
    return this;
  }

  public void start() {
    LOCAL.set(this);
  }

  @Override
  public String toString() {
    return "OrderBy(" + orders + ")";
  }

  public static OrderBy get() {
    return LOCAL.get();
  }

  public static void clear() {
    LOCAL.remove();
  }
}

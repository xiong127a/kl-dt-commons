package com.zb.kl.kldtcommons.jdbckl.util;

import lombok.Getter;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 常驻线程池
 *
 * @author wyt
 */
public class ResidentPool {

  @Getter
  private final int maxSize;
  private final ThreadPoolExecutor pool;

  public ResidentPool(int maxSize) {
    this.maxSize = maxSize;
    this.pool = new ThreadPoolExecutor(1, maxSize, 1, TimeUnit.MINUTES, new SynchronousQueue<>(),
        new ThreadFactoryBuilderKL().setDaemon(true).setNameFormat("resident-pool-%d").build(),
        this::rejectedExecution);
  }

  /**
   * 执行常驻任务
   *
   * @param runnable 任务
   */
  public void add(Runnable runnable) {
    if (pool.getActiveCount() >= maxSize) {
      throw new IllegalStateException("The number of threads has reached the maximum " + maxSize);
    }
    pool.execute(runnable);
  }

  /**
   * 获取当前任务数
   *
   * @return count
   */
  public int count() {
    return pool.getActiveCount();
  }

  /**
   * 关闭线程池
   */
  public void shutdown() {
    pool.shutdownNow();
  }

  private void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
    throw new IllegalStateException("The number of threads has reached the maximum " + maxSize);
  }
}

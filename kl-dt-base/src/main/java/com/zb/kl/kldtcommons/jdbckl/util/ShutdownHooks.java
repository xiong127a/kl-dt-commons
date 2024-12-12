package com.zb.kl.kldtcommons.jdbckl.util;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 关闭钩子
 *
 * @author wyt
 */
@Slf4j
@UtilityClass
public class ShutdownHooks {

  private final AtomicBoolean STATE = new AtomicBoolean(false);
  private final List<Runnable> TASKS = new ArrayList<>();
  private final Thread HOOK = ThreadUtils.defaultThreadFactory().newThread(ShutdownHooks::runTasks);

  /**
   * 添加钩子
   *
   * @param task 任务
   * @return 执行线程
   */
  public synchronized Thread add(final Runnable task) {
    Objects.requireNonNull(task);
    if (STATE.compareAndSet(false, true)) {
      log.info("Registering shutdown-hook: {}", HOOK);
      Runtime.getRuntime().addShutdownHook(HOOK);
    }
    log.info("Adding shutdown-hook task: {}", task);
    TASKS.add(task);
    return HOOK;
  }

  /**
   * 删除钩子
   *
   * @param task 任务
   */
  public synchronized void remove(final Runnable task) {
    Objects.requireNonNull(task);
    log.info("Removing shutdown-hook tasks: {}", task);
    TASKS.remove(task);
  }

  private synchronized void runTasks() {
    log.info("Running all shutdown-hook tasks");
    for (Runnable task : TASKS) {
      log.info("Running task: {}", task);
      try {
        task.run();
      } catch (Throwable e) {
        log.warn("Task failed", e);
      }
    }
    TASKS.clear();
  }

}

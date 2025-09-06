package com.akutagawa.aktlib.init;

import java.util.ArrayList;
import java.util.List;

public class ModInitializationHandler {
    private static final List<Runnable> MAIN_THREAD_TASKS = new ArrayList<>();

    /**
     * 注册一个需要在主线程执行的任务
     * @param task 要执行的任务
     */
    public static void registerMainThreadTask(Runnable task) {
        MAIN_THREAD_TASKS.add(task);
    }

    /**
     * 执行所有已注册的主线程任务
     */
    public static void runAllTasks() {
        for (Runnable task : MAIN_THREAD_TASKS) {
            try {
                task.run();
            } catch (Exception e) {
                // 记录错误但继续执行其他任务
                System.err.println("失败的主线程任务: " + e.getMessage());
                e.printStackTrace();
            }
        }
        MAIN_THREAD_TASKS.clear(); // 执行后清空，防止重复加载
    }

    /**
     * 获取当前等待执行的任务数量（用于调试）
     */
    public static int getPendingTaskCount() {
        return MAIN_THREAD_TASKS.size();
    }
}

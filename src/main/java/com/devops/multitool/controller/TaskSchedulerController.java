package com.devops.multitool.controller;

import com.devops.multitool.model.ScheduledTask;
import javafx.application.Platform;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Consumer;

/**
 * Controller for the Task Scheduler tool.
 * Manages in-memory tasks with timer-based reminders.
 */
public class TaskSchedulerController {

    private final List<ScheduledTask> tasks = new ArrayList<>();
    private Timer reminderTimer;
    private Consumer<ScheduledTask> onReminder;

    public TaskSchedulerController() {
        startReminderCheck();
    }

    /**
     * Set callback for when a task reminder triggers.
     */
    public void setOnReminder(Consumer<ScheduledTask> onReminder) {
        this.onReminder = onReminder;
    }

    /**
     * Add a new task.
     */
    public void addTask(ScheduledTask task) {
        tasks.add(task);
    }

    /**
     * Remove a task by index.
     */
    public void removeTask(int index) {
        if (index >= 0 && index < tasks.size()) {
            tasks.remove(index);
        }
    }

    /**
     * Mark a task as completed.
     */
    public void completeTask(int index) {
        if (index >= 0 && index < tasks.size()) {
            tasks.get(index).setCompleted(true);
        }
    }

    /**
     * Get all tasks.
     */
    public List<ScheduledTask> getTasks() {
        return new ArrayList<>(tasks);
    }

    /**
     * Starts a timer that checks for due tasks every 30 seconds.
     */
    private void startReminderCheck() {
        reminderTimer = new Timer(true); // daemon thread
        reminderTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                LocalDateTime now = LocalDateTime.now();
                for (ScheduledTask task : tasks) {
                    if (!task.isCompleted() && !task.isReminded()
                            && task.getDateTime() != null
                            && (task.getDateTime().isBefore(now) || task.getDateTime().isEqual(now))) {
                        task.setReminded(true);
                        if (onReminder != null) {
                            Platform.runLater(() -> onReminder.accept(task));
                        }
                    }
                }
            }
        }, 5000, 30000); // check every 30 seconds, start after 5 seconds
    }

    /**
     * Stop the reminder timer.
     */
    public void shutdown() {
        if (reminderTimer != null) {
            reminderTimer.cancel();
        }
    }
}

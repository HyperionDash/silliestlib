package net.hyper.silliestlib.utils.delay;

public class DelayHandler {
    public int ticks;
    public Runnable task;
    public int id;

    public DelayHandler(int ticks, Runnable task, int id) {
        this.ticks = ticks;
        this.task = task;
        this.id = id;
    }
}
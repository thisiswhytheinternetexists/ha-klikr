package com.etek.bluetoothlib.bluetooth;

/* JADX INFO: loaded from: classes.dex */
public class TaskItem {
    private int arg1;
    private int arg2;
    private int taskId;

    public TaskItem(int nTaskId, int nArg1, int nArg2) {
        this.taskId = nTaskId;
        this.arg1 = nArg1;
        this.arg2 = nArg2;
    }

    public void setTaskId(int nTaskId) {
        this.taskId = nTaskId;
    }

    public int getTaskId() {
        return this.taskId;
    }

    public void setArg1(int nArg1) {
        this.arg1 = nArg1;
    }

    public int getArg1() {
        return this.arg1;
    }

    public void setArg2(int nArg2) {
        this.arg2 = nArg2;
    }

    public int getArg2() {
        return this.arg2;
    }
}

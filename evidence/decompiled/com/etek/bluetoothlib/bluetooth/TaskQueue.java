package com.etek.bluetoothlib.bluetooth;

import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class TaskQueue {
    private List<TaskItem> mSrc = new ArrayList();

    public boolean push(TaskItem item) {
        int nSize = this.mSrc.size();
        int nCount = 0;
        for (int i = 0; i < nSize; i++) {
            if (this.mSrc.get(i).getTaskId() == item.getTaskId()) {
                nCount++;
            }
        }
        while (true) {
            int nCount2 = nCount;
            nCount = nCount2 - 1;
            if (nCount2 > 0) {
                int nSize2 = this.mSrc.size();
                int i2 = 0;
                while (i2 < nSize2 && this.mSrc.get(i2).getTaskId() != item.getTaskId()) {
                    i2++;
                }
                this.mSrc.remove(i2);
            } else {
                return this.mSrc.add(item);
            }
        }
    }

    public TaskItem poll() {
        if (this.mSrc.size() <= 0) {
            return null;
        }
        TaskItem item = this.mSrc.get(0);
        TaskItem item2 = item;
        this.mSrc.remove(0);
        return item2;
    }
}

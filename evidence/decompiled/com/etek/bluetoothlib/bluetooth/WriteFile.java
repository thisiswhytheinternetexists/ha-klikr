package com.etek.bluetoothlib.bluetooth;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class WriteFile {
    private FileOutputStream mOutputStream;

    public WriteFile(String path, String name) {
        this.mOutputStream = null;
        try {
            this.mOutputStream = new FileOutputStream(path + "/" + name);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    public boolean writeData(byte[] data) {
        if (this.mOutputStream != null) {
            try {
                this.mOutputStream.write(data);
                return true;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public void free() {
        if (this.mOutputStream != null) {
            try {
                this.mOutputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}

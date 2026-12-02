package com.vandenheste.klikr.utils;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.etek.bluetoothlib.util.KLog;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.db.MyDbUtils;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class DrawUtils {
    public static List<LearningBean> getPanel(Context context, int type, String dev_local) {
        int[] keysId = getKeysId(type);
        List<LearningBean> list = new ArrayList<>();
        String email = PreferenceUtils.getEmailAddr(context);
        for (int i = 0; i < keysId.length; i++) {
            LearningBean bean = MyDbUtils.getKeyList(context, keysId[i]);
            if (bean != null) {
                list.add(bean);
            } else {
                KLog.d("null = " + keysId[i]);
            }
        }
        for (int i2 = 0; i2 < list.size(); i2++) {
            LearningBean bean2 = list.get(i2);
            bean2.dev_local = dev_local;
            bean2.study_cmd = "";
            bean2.user = email;
        }
        return list;
    }

    private static String generateSQLQuery(int[] ids) {
        StringBuilder sb = new StringBuilder();
        sb.append(" where");
        for (int i = 0; i < ids.length; i++) {
            if (i != 0) {
                sb.append(" or");
            }
            sb.append(" key_code = ");
            String value = ids[i] + "";
            sb.append(value);
        }
        KLog.d(sb.toString());
        return sb.toString();
    }

    public static int[] getKeysId(int type) {
        switch (type) {
            case 1:
                int[] keysId = {1, 2, 3, 4, 5, 6, 7, 8, 51, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 40};
                return keysId;
            case 2:
            default:
                return null;
            case 3:
                int[] keysId2 = {1, 2, 3, 34, 35, 36, 37, 8, 51, 9, 10, 11, 12, 13, 14, 15, 16, 17, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 40};
                return keysId2;
            case 4:
                int[] keysId3 = {1, 2, 3, 32, 33, 6, 7, 8, 51, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 40};
                return keysId3;
            case 5:
                int[] keysId4 = {1, 43, 41, 42, 5, 6, 7, 8, 51, 9, 10, 11, 12, 13, 14, 15, 16, 17, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 40};
                return keysId4;
            case 6:
                int[] keysId5 = {1, 13, 14, 18, 19, 20, 21};
                return keysId5;
            case 7:
                int[] keysId6 = {10, 8, 51, 13, 14, 15, 16, 17};
                return keysId6;
            case 8:
                int[] keysId7 = {11, 38, 10, 36, 8, 51, 37, 13, 14, 15, 16, 17};
                return keysId7;
            case 9:
                int[] keysId8 = {10, 49, 50, 39, 36, 8, 51, 37, 13, 14, 15, 16, 17};
                return keysId8;
            case 10:
                int[] keysId9 = {1, 2, 3, 4, 5, 6, 7, 8, 51, 9, 10, 11, 12, 13, 14, 15, 16, 17, 53, 54, 55, 56, 57, 58, 59, 60, 61};
                return keysId9;
        }
    }

    public static List<LearningBean> getStudyList(Context ctx) {
        SQLiteDatabase db = MyDbUtils.openDatabase(ctx);
        if (db == null) {
            return null;
        }
        List<LearningBean> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("select * from t_temp_tv;", null);
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                LearningBean bean = new LearningBean();
                bean.key_code = cursor.getInt(2);
                bean.key_name = cursor.getString(3);
                bean.study_cmd = cursor.getString(7);
                bean.unique_id = cursor.getString(10);
                bean.dev_local = cursor.getString(11);
                bean.is_uploaded = cursor.getInt(8);
                bean.study_icon = cursor.getString(4);
                list.add(bean);
            }
            cursor.close();
            db.close();
            return list;
        }
        db.close();
        return null;
    }
}

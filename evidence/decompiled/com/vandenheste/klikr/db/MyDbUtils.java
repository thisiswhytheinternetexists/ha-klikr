package com.vandenheste.klikr.db;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.etek.bluetoothlib.util.KLog;
import com.vandenheste.klikr.bean.AirConState;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.DeviceTypeBean;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.bean.RoomInfo;
import com.vandenheste.klikr.bean.RoomTypeBean;
import com.vandenheste.klikr.bean.SearchDeviceBean;
import com.vandenheste.klikr.utils.MyResUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class MyDbUtils {
    public static final int AIRCON_LIST = 16;
    public static final int AIRCON_STATE = 17;
    public static final int BRAND = 0;
    public static final int DELETE = 19;
    public static final int DEVICE_LIST = 11;
    public static final int DEVICE_TYPE = 15;
    public static final int IR_FORMAT = 3;
    public static final int IR_KEY = 4;
    public static final int IR_MACHINE = 2;
    public static final int IR_RED = 5;
    public static final int IR_STUDY = 12;
    public static final int IR_TYPE = 7;
    public static final int MACHINE_TYPE = 1;
    public static final int OPTER_LOG = 13;
    public static final int RED_VALUE = 6;
    public static final int ROOM = 10;
    public static final int ROOM_TYPE = 14;
    public static final int UPDATE_RECORD = 18;
    public static final int USER = 8;
    public static final int USER_INFO = 9;

    public static SQLiteDatabase openDatabase(Context ctx) {
        try {
            String databaseFilename = ctx.getDatabasePath("remote.db").getPath();
            File file = new File(databaseFilename);
            if (!file.exists() || file.length() <= 0) {
                return null;
            }
            return SQLiteDatabase.openOrCreateDatabase(databaseFilename, (SQLiteDatabase.CursorFactory) null);
        } catch (Exception e) {
            return null;
        }
    }

    public static String getTableName(int type) {
        switch (type) {
            case 0:
                return "t_brand";
            case 1:
                return "t_machine_type";
            case 2:
                return "t_ir_machine";
            case 3:
                return "t_ir_format";
            case 4:
                return "t_ir_key";
            case 5:
                return "t_red";
            case 6:
                return "t_red_value";
            case 7:
                return "t_ir_type";
            case 8:
                return "t_user";
            case 9:
                return "t_user_info";
            case 10:
                return "t_room";
            case 11:
                return "t_device_list";
            case 12:
                return "t_ir_study";
            case 13:
                return "t_opter_log";
            case 14:
                return "t_room_type";
            case 15:
                return "t_device_type";
            case 16:
                return "t_aircon_list";
            case 17:
                return "t_aircon_state";
            case 18:
                return "t_update_record";
            case 19:
                return "t_delete";
            default:
                return null;
        }
    }

    public static List<String> sqlSentence(int ver) {
        List<String> list = new ArrayList<>();
        switch (ver) {
            case 100:
                String[] sqls = {"update t_device_type set ir_type=10, background='television_bg' where type_id = 9;", "insert into t_ir_key(key_code, key_name, key_display, key_icon, keys_count) values(53, 'TV', 'device_add_television', 'television_icon', 2);", "insert into t_ir_key(key_code, key_name, key_display, key_icon, keys_count) values(54, 'BLUE_RAY', 'device_add_bluray', 'blu_ray_player_icon', 2);", "insert into t_ir_key(key_code, key_name, key_display, key_icon, keys_count) values(55, 'CABLE_BOX', 'device_add_cable_box', 'cable_box', 2);", "insert into t_ir_key(key_code, key_name, key_display, key_icon, keys_count) values(56, 'CD', 'device_add_cd', 'cd_icon', 2);", "insert into t_ir_key(key_code, key_name, key_display, key_icon, keys_count) values(57, 'DVD', 'device_add_dvd', 'dvd_player_icon', 2);", "insert into t_ir_key(key_code, key_name, key_display, key_icon, keys_count) values(58, 'SPEAKER', 'device_add_speaker', 'speaker_icon', 2);", "insert into t_ir_key(key_code, key_name, key_display, key_icon, keys_count) values(59, 'PROJECTOR', 'device_add_projector', 'projector_icon', 2);", "insert into t_ir_key(key_code, key_name, key_display, key_icon, keys_count) values(60, 'AV', 'device_add_av', 'audio_video_icon', 2);", "insert into t_ir_key(key_code, key_name, key_display, key_icon, keys_count) values(61, 'VCR', 'device_add_vcr', 'vcr_icon', 2);"};
                List<String> temp = Arrays.asList(sqls);
                list.addAll(temp);
            default:
                return list;
        }
    }

    public static void updateDBData(Context ctx, int ver) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db != null && db.isOpen()) {
            List<String> sqlList = sqlSentence(ver);
            for (int i = 0; i < sqlList.size(); i++) {
                String sql = sqlList.get(i);
                db.execSQL(sql, new Object[0]);
            }
            db.close();
        }
    }

    public static String getVersion(Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        Cursor cursor = db.rawQuery("select version_name from t_version;", null);
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            String version = cursor.getString(0);
            cursor.close();
            db.close();
            return version;
        }
        db.close();
        return null;
    }

    public static void updateVersion(String version, Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            db.execSQL("update t_version set version_name = ?;", new Object[]{version});
            db.close();
        }
    }

    public static List<RoomInfo> getRoomInfoList(Context ctx, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        List<RoomInfo> list = new ArrayList<>();
        String sql = "select * from " + getTableName(10) + " where user = ? ORDER BY room_index;";
        Cursor cursor = db.rawQuery(sql, new String[]{user});
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                RoomInfo info = new RoomInfo();
                info.room_name = cursor.getString(1);
                info.room_icon = cursor.getString(4);
                info.room_type = cursor.getInt(2);
                info.unique_id = cursor.getString(5);
                info.is_uploaded = cursor.getInt(6);
                info.create_time = cursor.getString(7);
                info.lastDeviceId = cursor.getInt(8);
                info.is_share = cursor.getInt(9);
                info.user = cursor.getString(10);
                info.local_id = cursor.getString(11);
                info.room_index = cursor.getInt(12);
                info.counts = getDeviceCountByRoom(ctx, info.local_id, user);
                list.add(info);
            }
            cursor.close();
            db.close();
            return list;
        }
        db.close();
        return null;
    }

    public static String getRoomNameByLocal(Context ctx, String room_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select room_name from " + getTableName(10) + " where local_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{room_local, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            String room_name = cursor.getString(0);
            cursor.close();
            db.close();
            return room_name;
        }
        db.close();
        return null;
    }

    public static RoomInfo getRoomInfo(Context ctx, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select * from " + getTableName(10) + " where local_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{local_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            RoomInfo info = new RoomInfo();
            info.room_name = cursor.getString(1);
            info.room_type = cursor.getInt(2);
            info.room_icon = cursor.getString(4);
            info.unique_id = cursor.getString(5);
            info.is_uploaded = cursor.getInt(6);
            info.create_time = cursor.getString(7);
            info.is_share = cursor.getInt(9);
            info.user = cursor.getString(10);
            info.local_id = cursor.getString(11);
            info.room_index = cursor.getInt(12);
            info.counts = getDeviceCountByRoom(ctx, info.local_id, user);
            cursor.close();
            db.close();
            return info;
        }
        db.close();
        return null;
    }

    public static int getRoomIndex(Context ctx, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return -1;
        }
        String sql = "select * from " + getTableName(10) + " where local_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{local_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(12);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return -1;
    }

    public static int getRoomInfoUnique(Context ctx, String unique_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select count(*) from " + getTableName(10) + " where unique_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{unique_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 0;
    }

    public static int getRoomInfoLocal(Context ctx, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select count(*) from " + getTableName(10) + " where local_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{local_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 0;
    }

    public static int getRoomCount(Context ctx, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select count(*) from " + getTableName(10) + " where user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 0;
    }

    public static void insertRoomInfo(RoomInfo bean, Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "insert into " + getTableName(10) + "(room_id,room_name, room_icon,room_type, create_time, unique_id,is_share,user,is_uploaded,local_id,reserved,room_index) values(?,?,?,?,?,?,?,?,?,?,?,?);";
            db.execSQL(sql, new Object[]{1, bean.room_name, bean.room_icon, Integer.valueOf(bean.room_type), bean.create_time, bean.unique_id, Integer.valueOf(bean.is_share), bean.user, Integer.valueOf(bean.is_uploaded), bean.local_id, Integer.valueOf(bean.lastDeviceId), Integer.valueOf(bean.room_index)});
            db.close();
        }
    }

    public static void updateRoomUnique(String unique_id, String local_id, Context ctx, String email) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(10) + " set unique_id = ?,is_uploaded = 1 where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{unique_id, local_id, email});
            db.close();
        }
    }

    public static void updateRoomIndex(Context ctx, int room_index, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(10) + " set room_index = ? where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{Integer.valueOf(room_index), local_id, user});
            db.close();
        }
    }

    public static void updateRoomLastDevLocal(String dev_local, String room_local, String user, Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(10) + " set reserved = ? where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{dev_local, room_local, user});
            db.close();
        }
    }

    public static void updateRoomUniqueByLocal(Context ctx, String unique_id, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(10) + " set unique_id = ?,is_uploaded = 1 where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{unique_id, local_id, user});
            db.close();
        }
    }

    public static boolean getRoomName(Context ctx, String room_name, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return false;
        }
        String sql = "select room_id from " + getTableName(10) + " where room_name = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{room_name, user});
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count != 0;
    }

    public static String getLastDevLocal(Context ctx, String room_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return "";
        }
        String sql = "select reserved from " + getTableName(10) + " where local_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{room_local, user});
        if (cursor != null && cursor.getCount() > 0) {
            cursor.moveToNext();
            String string = cursor.getString(0);
            cursor.close();
            db.close();
            return string;
        }
        cursor.close();
        db.close();
        return "";
    }

    public static void deleteRoomInfo(Context ctx, String room_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "delete from " + getTableName(10) + " where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{room_local, user});
            db.close();
        }
    }

    public static List<RoomTypeBean> getRoomTypeList(Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        List<RoomTypeBean> list = new ArrayList<>();
        String sql = "select * from " + getTableName(14) + ";";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                RoomTypeBean bean = new RoomTypeBean();
                bean.type_id = cursor.getInt(0);
                bean.type_name = MyResUtils.getRoomName(bean.type_id);
                bean.img_url = cursor.getString(2);
                bean.isDefault = cursor.getInt(3);
                list.add(bean);
            }
            cursor.close();
            db.close();
            return list;
        }
        db.close();
        return null;
    }

    public static List<DeviceTypeBean> getDeviceTypeList(Context ctx, int parent) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        List<DeviceTypeBean> list = new ArrayList<>();
        String sql = "select * from " + getTableName(15) + " where parent = " + parent + " ORDER BY type_id;";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                DeviceTypeBean bean = new DeviceTypeBean();
                bean.type_id = cursor.getInt(0);
                bean.type_name = MyResUtils.getDeviceName(bean.type_id);
                bean.img_url = cursor.getString(2);
                bean.isDefault = cursor.getInt(3);
                bean.ir_type = cursor.getInt(5);
                list.add(bean);
            }
            cursor.close();
            db.close();
            return list;
        }
        db.close();
        return null;
    }

    public static int getDeviceTypeCount(Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select * from " + getTableName(15) + ";";
        Cursor cursor = db.rawQuery(sql, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    public static void insertDeviceType(DeviceTypeBean bean, Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "insert into " + getTableName(15) + "(type_id, type_name, img_url, is_default) values(?,?,?,?);";
            db.execSQL(sql, new Object[]{Integer.valueOf(bean.type_id), bean.type_name, bean.img_url, Integer.valueOf(bean.isDefault)});
            db.close();
        }
    }

    public static int getDeviceNameCount(Context ctx, String dev_name, String room_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select * from " + getTableName(11) + " where dev_name = ? and room_local = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{dev_name, room_local, user});
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    public static List<DeviceListBean> getDeviceList(Context ctx, String room_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        List<DeviceListBean> list = new ArrayList<>();
        String sql = "select * from " + getTableName(11) + " where room_local = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{room_local, user});
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                DeviceListBean bean = new DeviceListBean();
                bean.unique_id = cursor.getString(1);
                bean.dev_name = cursor.getString(2);
                bean.type_id = cursor.getInt(3);
                bean.model_id = cursor.getInt(4);
                bean.dev_mac = cursor.getString(5);
                bean.dev_icon = cursor.getString(8);
                bean.create_time = cursor.getString(9);
                bean.is_uploaded = cursor.getInt(12);
                bean.ir_type = cursor.getInt(13);
                bean.is_share = cursor.getInt(14);
                bean.brand = cursor.getString(15);
                bean.pin_code = cursor.getString(16);
                bean.user = cursor.getString(17);
                bean.local_id = cursor.getString(18);
                bean.room_local = cursor.getString(19);
                list.add(bean);
            }
            cursor.close();
            db.close();
            return list;
        }
        db.close();
        return list;
    }

    public static List<DeviceListBean> getAllDeviceList(Context ctx, String email) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        List<DeviceListBean> list = new ArrayList<>();
        String sql = "select * from " + getTableName(11) + " where user ='" + email + "';";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                DeviceListBean bean = new DeviceListBean();
                bean.unique_id = cursor.getString(1);
                bean.dev_name = cursor.getString(2);
                bean.type_id = cursor.getInt(3);
                bean.model_id = cursor.getInt(4);
                bean.dev_mac = cursor.getString(5);
                bean.dev_icon = cursor.getString(8);
                bean.create_time = cursor.getString(9);
                bean.is_uploaded = cursor.getInt(12);
                bean.ir_type = cursor.getInt(13);
                bean.is_share = cursor.getInt(14);
                bean.brand = cursor.getString(15);
                bean.pin_code = cursor.getString(16);
                bean.user = cursor.getString(17);
                bean.local_id = cursor.getString(18);
                bean.room_local = cursor.getString(19);
                list.add(bean);
            }
            cursor.close();
            db.close();
            return list;
        }
        db.close();
        return list;
    }

    public static void insertDeviceList(DeviceListBean bean, Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "insert into " + getTableName(11) + "(room_id,dev_id, dev_name, type_id, dev_icon,ir_type,model_id,is_uploaded,dev_mac,create_time,is_share,unique_id,brand,pin_code,user,local_id,room_local) values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);";
            db.execSQL(sql, new Object[]{1, 1, bean.dev_name, Integer.valueOf(bean.type_id), bean.dev_icon, Integer.valueOf(bean.ir_type), Integer.valueOf(bean.model_id), Integer.valueOf(bean.is_uploaded), bean.dev_mac, bean.create_time, Integer.valueOf(bean.is_share), bean.unique_id, bean.brand, bean.pin_code, bean.user, bean.local_id, bean.room_local});
            db.close();
        }
    }

    public static void updateDeviceUnique(String unique_id, String dev_local, Context ctx, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(11) + " set unique_id = ?,is_uploaded = 1 where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{unique_id, dev_local, user});
            db.close();
        }
    }

    public static void updateDevice(Context ctx, DeviceListBean bean, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(11) + " set brand = ?,model_id = ?,create_time = ? where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{bean.brand, Integer.valueOf(bean.model_id), bean.create_time, bean.local_id, user});
            db.close();
        }
    }

    public static int getDeviceCountByRoom(Context ctx, String room_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select dev_id from " + getTableName(11) + " where room_local = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{room_local, user});
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    public static int getAllDeviceCount(Context ctx, String email) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select dev_id from " + getTableName(11) + " where user = '" + email + "';";
        Cursor cursor = db.rawQuery(sql, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    public static int getDeviceListExist(Context ctx, String dev_mac, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select dev_id from " + getTableName(11) + " where dev_mac = '" + dev_mac + "' and user = '" + user + "';";
        Cursor cursor = db.rawQuery(sql, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    public static void deleteDeviceListByRoom(Context ctx, String room_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "delete from " + getTableName(11) + " where room_local = ? and user = ?;";
            db.execSQL(sql, new Object[]{room_local, user});
            db.close();
        }
    }

    public static void deleteDeviceByLocal(Context ctx, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "delete from " + getTableName(11) + " where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{local_id, user});
            db.close();
        }
    }

    public static void deleteDeviceAndCmdByRoom(Context ctx, String room_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            List<String> list = new ArrayList<>();
            String sql = "select local_id from " + getTableName(11) + " where room_local = ? and user = ? ;";
            Cursor cursor = db.rawQuery(sql, new String[]{room_local, user});
            if (cursor != null && cursor.getCount() > 0) {
                while (cursor.moveToNext()) {
                    list.add(cursor.getString(0));
                }
                cursor.close();
                db.close();
            }
            if (db.isOpen()) {
                db.close();
            }
            deleteDeviceListByRoom(ctx, room_local, user);
            for (int i = 0; i < list.size(); i++) {
                deleteStudyCmdByDevice(ctx, list.get(i), user);
            }
        }
    }

    public static void insertStudyKey(LearningBean bean, Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "insert into " + getTableName(12) + "(study_id,dev_id,room_id,key_code,study_cmd,key_name,is_uploaded,create_time,study_icon,is_share,unique_id,user,local_id,dev_local) values(?,?,?,?,?,?,?,?,?,?,?,?,?,?);";
            db.execSQL(sql, new Object[]{1, 1, 1, Integer.valueOf(bean.key_code), bean.study_cmd, bean.key_name, Integer.valueOf(bean.is_uploaded), bean.create_time, bean.study_icon, Integer.valueOf(bean.is_share), bean.unique_id, bean.user, bean.local_id, bean.dev_local});
            db.close();
        }
    }

    public static void updateStudykeyUnique(String unique_id, String local_id, Context ctx, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(12) + " set unique_id = ?,is_uploaded = 1 where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{unique_id, local_id, user});
            db.close();
        }
    }

    public static void updateStudyInfo(Context ctx, LearningBean bean, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(12) + " set study_cmd = ? where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{bean.study_cmd, bean.local_id, user});
            db.close();
        }
    }

    public static void updateStudyKey(Context ctx, LearningBean bean, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(12) + " set study_cmd = ?,create_time = ? where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{bean.study_cmd, bean.create_time, bean.local_id, user});
            db.close();
        }
    }

    public static List<LearningBean> getStudyList(Context ctx, String dev_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        List<LearningBean> list = new ArrayList<>();
        String sql = "select * from " + getTableName(12) + " where dev_local = ? and user = ? ;";
        Cursor cursor = db.rawQuery(sql, new String[]{dev_local, user});
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                LearningBean bean = new LearningBean();
                bean.key_code = cursor.getInt(2);
                bean.key_name = cursor.getString(3);
                bean.study_icon = cursor.getString(4);
                bean.study_cmd = cursor.getString(7);
                bean.is_uploaded = cursor.getInt(8);
                bean.create_time = cursor.getString(9);
                bean.unique_id = cursor.getString(10);
                bean.dev_local = cursor.getString(11);
                bean.is_share = cursor.getInt(12);
                bean.user = cursor.getString(13);
                bean.local_id = cursor.getString(14);
                list.add(bean);
            }
            cursor.close();
            db.close();
            return list;
        }
        db.close();
        return null;
    }

    public static List<LearningBean> getStudyListByDevice(Context ctx, String dev_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        List<LearningBean> list = new ArrayList<>();
        String sql = "select * from " + getTableName(12) + " where dev_local = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{dev_local, user});
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                LearningBean bean = new LearningBean();
                bean.key_code = cursor.getInt(2);
                bean.counts = getKeyCounts(bean.key_code, ctx);
                bean.key_name = cursor.getString(3);
                bean.study_icon = cursor.getString(4);
                bean.study_cmd = cursor.getString(7);
                bean.is_uploaded = cursor.getInt(8);
                bean.create_time = cursor.getString(9);
                bean.unique_id = cursor.getString(10);
                bean.dev_local = cursor.getString(11);
                bean.is_share = cursor.getInt(12);
                bean.user = cursor.getString(13);
                bean.local_id = cursor.getString(14);
                list.add(bean);
            }
            cursor.close();
            db.close();
            return list;
        }
        db.close();
        return null;
    }

    public static List<LearningBean> getAllStudyList(Context ctx, String email) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        List<LearningBean> list = new ArrayList<>();
        String sql = "select * from " + getTableName(12) + " where user ='" + email + "';";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                LearningBean bean = new LearningBean();
                bean.key_code = cursor.getInt(2);
                bean.counts = getKeyCounts(bean.key_code, ctx);
                bean.key_name = cursor.getString(3);
                bean.study_icon = cursor.getString(4);
                bean.study_cmd = cursor.getString(7);
                bean.is_uploaded = cursor.getInt(8);
                bean.create_time = cursor.getString(9);
                bean.unique_id = cursor.getString(10);
                bean.dev_local = cursor.getString(11);
                bean.is_share = cursor.getInt(12);
                bean.user = cursor.getString(13);
                bean.local_id = cursor.getString(14);
                list.add(bean);
            }
            cursor.close();
            db.close();
            return list;
        }
        db.close();
        return null;
    }

    public static LearningBean getKeyByLocal(Context ctx, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select * from " + getTableName(12) + " where local_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{local_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            LearningBean bean = new LearningBean();
            bean.key_code = cursor.getInt(2);
            bean.key_name = cursor.getString(3);
            bean.study_icon = cursor.getString(4);
            bean.study_cmd = cursor.getString(7);
            bean.is_uploaded = cursor.getInt(8);
            bean.create_time = cursor.getString(9);
            bean.unique_id = cursor.getString(10);
            bean.dev_local = cursor.getString(11);
            bean.is_share = cursor.getInt(12);
            bean.user = cursor.getString(13);
            bean.local_id = cursor.getString(14);
            cursor.close();
            db.close();
            return bean;
        }
        db.close();
        return null;
    }

    public static String getKeyUnique(Context ctx, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select * from " + getTableName(12) + " where local_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{local_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            String string = cursor.getString(10);
            cursor.close();
            db.close();
            return string;
        }
        db.close();
        return null;
    }

    public static String getStudyKeyCmd(Context ctx, int key_code, String dev_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select study_cmd from " + getTableName(12) + " where key_code = ? and dev_local = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{key_code + "", dev_local, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            String string = cursor.getString(0);
            cursor.close();
            db.close();
            return string;
        }
        db.close();
        return null;
    }

    public static void deleteStudyCmdByDevice(Context ctx, String dev_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "delete from " + getTableName(12) + " where dev_local = ? and user = ?;";
            db.execSQL(sql, new Object[]{dev_local, user});
            db.close();
        }
    }

    public static void deleteStudyCmdByLocal(Context ctx, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "delete from " + getTableName(12) + " where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{local_id, user});
            db.close();
        }
    }

    public static List<SearchDeviceBean> getAirList(Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        List<SearchDeviceBean> list = new ArrayList<>();
        String sql = "select * from " + getTableName(16) + ";";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                SearchDeviceBean bean = new SearchDeviceBean();
                bean.id = cursor.getInt(0);
                bean.name = cursor.getString(1);
                list.add(bean);
            }
            cursor.close();
            db.close();
            return list;
        }
        db.close();
        return null;
    }

    public static LearningBean getKeyList(Context ctx, int keyCode) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select * from " + getTableName(4) + " where key_code = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{keyCode + ""});
        KLog.d(keyCode + " - cursor.getCount() = " + cursor.getCount());
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            LearningBean bean = new LearningBean();
            bean.key_code = cursor.getInt(0);
            bean.key_name = cursor.getString(2);
            bean.study_icon = cursor.getString(3);
            bean.counts = cursor.getInt(4);
            cursor.close();
            db.close();
            return bean;
        }
        db.close();
        return null;
    }

    public static String getStudyIcon(Context ctx, int keyCode) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select key_icon from " + getTableName(4) + " where key_code = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{keyCode + ""});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            String string = cursor.getString(0);
            cursor.close();
            db.close();
            return string;
        }
        db.close();
        return null;
    }

    public static int getKeyCounts(int key_code, Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 1;
        }
        String sql = "select keys_count from " + getTableName(4) + " where key_code = " + key_code + ";";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 1;
    }

    public static String getPaneBg(int room_type, Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select background from " + getTableName(15) + " where type_id = " + room_type + ";";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            String string = cursor.getString(0);
            cursor.close();
            db.close();
            return string;
        }
        db.close();
        return null;
    }

    public static AirConState getAirconState(String dev_local, Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select * from " + getTableName(17) + " where dev_local = '" + dev_local + "';";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            AirConState state = new AirConState();
            state.dev_local = cursor.getString(0);
            state.power_state = cursor.getInt(1);
            state.mode_state = cursor.getInt(2);
            state.temp_state = cursor.getInt(3);
            state.wind_speed = cursor.getInt(4);
            state.wind_mode = cursor.getInt(5);
            cursor.close();
            db.close();
            return state;
        }
        db.close();
        return null;
    }

    public static void deleteAirconState(Context ctx, String dev_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "delete from " + getTableName(17) + " where dev_local = ? and user = ?;";
            db.execSQL(sql, new Object[]{dev_local, user});
            db.close();
        }
    }

    public static void insertAirconState(AirConState state, Context ctx) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "insert into " + getTableName(17) + "(dev_local, power_state, mode_state,temp_state, wind_speed,wind_mode) values(?,?,?,?,?,?);";
            db.execSQL(sql, new Object[]{state.dev_local, Integer.valueOf(state.power_state), Integer.valueOf(state.mode_state), Integer.valueOf(state.temp_state), Integer.valueOf(state.wind_speed), Integer.valueOf(state.wind_mode)});
            db.close();
        }
    }

    public static void updateAirconState(AirConState state, Context ctx) {
        if (state != null) {
            SQLiteDatabase db = openDatabase(ctx);
            if (db.isOpen()) {
                String sql = "update " + getTableName(17) + " set dev_local = ?,power_state = ?,mode_state = ?,temp_state = ?,wind_speed = ?,wind_mode = ? where dev_local = ?;";
                db.execSQL(sql, new Object[]{state.dev_local, Integer.valueOf(state.power_state), Integer.valueOf(state.mode_state), Integer.valueOf(state.temp_state), Integer.valueOf(state.wind_speed), Integer.valueOf(state.wind_mode), state.dev_local});
                db.close();
            }
        }
    }

    public static int getDeviceCountByType(Context ctx, int type_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select count(*) from " + getTableName(11) + " where type_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{type_id + "", user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 0;
    }

    public static DeviceListBean getDeviceIdType(Context ctx, int type_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select * from " + getTableName(11) + " where type_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{type_id + "", user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            DeviceListBean bean = new DeviceListBean();
            bean.dev_name = cursor.getString(2);
            bean.type_id = cursor.getInt(3);
            bean.model_id = cursor.getInt(4);
            bean.dev_icon = cursor.getString(8);
            bean.ir_type = cursor.getInt(13);
            bean.unique_id = cursor.getString(1);
            bean.dev_mac = cursor.getString(5);
            bean.is_uploaded = cursor.getInt(12);
            bean.is_share = cursor.getInt(14);
            bean.brand = cursor.getString(15);
            bean.pin_code = cursor.getString(16);
            bean.user = cursor.getString(17);
            bean.local_id = cursor.getString(18);
            cursor.close();
            db.close();
            return bean;
        }
        db.close();
        return null;
    }

    public static DeviceListBean getDeviceByRoomAndType(Context ctx, int type_id, String room_local, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select * from " + getTableName(11) + " where type_id = ? and room_local = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{type_id + "", room_local, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            DeviceListBean bean = new DeviceListBean();
            bean.dev_name = cursor.getString(2);
            bean.type_id = cursor.getInt(3);
            bean.model_id = cursor.getInt(4);
            bean.dev_icon = cursor.getString(8);
            bean.ir_type = cursor.getInt(13);
            bean.unique_id = cursor.getString(1);
            bean.dev_mac = cursor.getString(5);
            bean.is_uploaded = cursor.getInt(12);
            bean.is_share = cursor.getInt(14);
            bean.brand = cursor.getString(15);
            bean.pin_code = cursor.getString(16);
            bean.user = cursor.getString(17);
            bean.local_id = cursor.getString(18);
            cursor.close();
            db.close();
            return bean;
        }
        db.close();
        return null;
    }

    public static DeviceListBean getDeviceByLocal(Context ctx, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select * from " + getTableName(11) + " where local_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{local_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            DeviceListBean bean = new DeviceListBean();
            bean.dev_name = cursor.getString(2);
            bean.type_id = cursor.getInt(3);
            bean.model_id = cursor.getInt(4);
            bean.dev_icon = cursor.getString(8);
            bean.ir_type = cursor.getInt(13);
            bean.unique_id = cursor.getString(1);
            bean.dev_mac = cursor.getString(5);
            bean.is_uploaded = cursor.getInt(12);
            bean.is_share = cursor.getInt(14);
            bean.brand = cursor.getString(15);
            bean.pin_code = cursor.getString(16);
            bean.user = cursor.getString(17);
            cursor.close();
            db.close();
            return bean;
        }
        db.close();
        return null;
    }

    public static int getDeviceKeyByType(Context ctx, String dev_local, int key_code, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select count(*) from " + getTableName(12) + " where dev_local = ? and key_code = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{dev_local, key_code + "", user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 0;
    }

    public static int getUpdateRecordCount(Context ctx, String dev_mac) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select * from " + getTableName(18) + " where dev_mac = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{dev_mac});
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    public static String getUpdateVersion(Context ctx, String dev_mac) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String result = null;
        String sql = "select version from " + getTableName(18) + " where dev_mac = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{dev_mac});
        int count = cursor.getCount();
        if (count == 1) {
            cursor.moveToNext();
            result = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return result;
    }

    public static void insertUpdateRecord(Context context, String dev_mac, String version) {
        SQLiteDatabase db = openDatabase(context);
        if (db != null && db.isOpen()) {
            String sql = "insert into " + getTableName(18) + "(dev_mac, version) values(?,?);";
            db.execSQL(sql, new Object[]{dev_mac, version});
            db.close();
        }
    }

    public static void updateUpdateRecord(Context context, String dev_mac, String version) {
        SQLiteDatabase db = openDatabase(context);
        if (db != null && db.isOpen()) {
            String sql = "update " + getTableName(18) + " set version = ? where dev_mac = ?;";
            db.execSQL(sql, new Object[]{version, dev_mac});
            db.close();
        }
    }

    public static int getDeviceUniqueCount(Context ctx, String unique_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select count(*) from " + getTableName(11) + " where unique_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{unique_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 0;
    }

    public static int getDeviceLocal(Context ctx, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select count(*) from " + getTableName(11) + " where local_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{local_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 0;
    }

    public static void updateDeviceUniqueByLocal(Context ctx, String unique_id, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(11) + " set unique_id = ?,is_uploaded = 1 where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{unique_id, local_id, user});
            db.close();
        }
    }

    public static int getStudyInfoUniqueCount(Context ctx, String unique_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select count(*) from " + getTableName(12) + " where unique_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{unique_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 0;
    }

    public static int getStudyInfoLocal(Context ctx, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select count(*) from " + getTableName(12) + " where local_id = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{local_id, user});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 0;
    }

    public static void updateStudyUniqueByLocal(Context ctx, String unique_id, String local_id, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db.isOpen()) {
            String sql = "update " + getTableName(12) + " set unique_id = ?,is_uploaded = 1 where local_id = ? and user = ?;";
            db.execSQL(sql, new Object[]{unique_id, local_id, user});
            db.close();
        }
    }

    public static String getPinCodeByMac(Context ctx, String dev_mac, String user) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select pin_code from " + getTableName(11) + " where dev_mac = ? and user = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{dev_mac, user});
        if (cursor != null && cursor.getCount() > 0) {
            cursor.moveToNext();
            String string = cursor.getString(0);
            cursor.close();
            db.close();
            return string;
        }
        db.close();
        return null;
    }

    public static String getTypeNameById(Context ctx, int type_id) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return null;
        }
        String sql = "select type_name from " + getTableName(15) + " where type_id = ?;";
        Cursor cursor = db.rawQuery(sql, new String[]{type_id + ""});
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            String string = cursor.getString(0);
            cursor.close();
            db.close();
            return string;
        }
        db.close();
        return null;
    }

    public static void insertDeleteList(Context ctx, String local_id) {
        int deleteCount = getDeleteExist(ctx, local_id);
        if (deleteCount <= 0) {
            SQLiteDatabase db = openDatabase(ctx);
            if (db.isOpen()) {
                String sql = "insert into " + getTableName(19) + "(local_id) values(?);";
                db.execSQL(sql, new Object[]{local_id});
                db.close();
            }
        }
    }

    public static void deleteSuccessState(Context ctx, String local_id) {
    }

    public static int getDeleteExist(Context ctx, String local_id) {
        SQLiteDatabase db = openDatabase(ctx);
        if (db == null) {
            return 0;
        }
        String sql = "select count(*) from " + getTableName(19) + " where local_id = '" + local_id + "';";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null && cursor.getCount() == 1) {
            cursor.moveToNext();
            int i = cursor.getInt(0);
            cursor.close();
            db.close();
            return i;
        }
        db.close();
        return 0;
    }
}

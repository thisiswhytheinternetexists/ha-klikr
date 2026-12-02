package com.vandenheste.klikr.bean;

/* JADX INFO: loaded from: classes.dex */
public class LearningBean {
    public static final int LEARNING = 1;
    public static final int LEARN_FINISH = 2;
    public static final int PICTURE = 0;
    public static final int START_LEARN = 0;
    public static final int TEXT = 1;
    public boolean changed;
    public int counts;
    public boolean hasStudyBefore;
    public String isNew;
    public boolean isNewItem;
    public int is_share;
    public int is_uploaded;
    public int key_code;
    public String name;
    public String study_icon;
    public int type = 0;
    public boolean isClick = false;
    public boolean hasLearned = false;
    public int learnState = 0;
    public boolean learned = false;
    public String study_cmd = "";
    public String key_name = "";
    public String unique_id = "";
    public String dev_local = "";
    public String create_time = "";
    public String user = "";
    public String local_id = "";

    public LearningBean(String name) {
        this.name = name;
    }

    public LearningBean() {
    }

    public void copy(LearningBean temp) {
        temp.key_name = this.key_name;
        temp.type = this.type;
        temp.name = this.name;
        temp.study_icon = this.study_icon;
        temp.hasLearned = this.hasLearned;
        temp.learnState = this.learnState;
        temp.counts = this.counts;
        temp.key_code = this.key_code;
        temp.study_cmd = this.study_cmd;
        temp.is_uploaded = this.is_uploaded;
        temp.is_share = this.is_share;
        temp.unique_id = this.unique_id;
        temp.dev_local = this.dev_local;
        temp.create_time = this.create_time;
        temp.user = this.user;
        temp.isNew = this.isNew;
        temp.local_id = this.local_id;
    }
}

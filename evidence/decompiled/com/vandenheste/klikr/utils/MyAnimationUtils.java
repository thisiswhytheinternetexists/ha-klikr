package com.vandenheste.klikr.utils;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import com.vandenheste.klikr.R;

/* JADX INFO: loaded from: classes.dex */
public class MyAnimationUtils {
    public static Animation getAnimation(Context context, int type) {
        switch (type) {
            case 0:
                return AnimationUtils.loadAnimation(context, R.anim.actionbar_refresh);
            case 1:
                return AnimationUtils.loadAnimation(context, R.anim.actionbar_disappear);
            case 2:
                return AnimationUtils.loadAnimation(context, R.anim.fade_in);
            case 3:
                return AnimationUtils.loadAnimation(context, R.anim.shake);
            default:
                return null;
        }
    }

    public static void brightAnimation(final View view) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(view, "zhy", 0.85f, 1.0f).setDuration(500L);
        anim.start();
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.vandenheste.klikr.utils.MyAnimationUtils.1
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator animation) {
                float animatedValue = ((Float) animation.getAnimatedValue()).floatValue();
                view.setAlpha(animatedValue);
            }
        });
    }
}

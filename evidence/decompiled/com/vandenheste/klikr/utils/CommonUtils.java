package com.vandenheste.klikr.utils;

import android.content.Context;
import android.content.res.AssetManager;
import com.vandenheste.klikr.R;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

/* JADX INFO: loaded from: classes.dex */
public class CommonUtils {
    public static int getActionbarHeight(Context context) {
        int dimensionPixelSize = context.getResources().getDimensionPixelSize(R.dimen.abc_action_bar_default_height_material);
        return dimensionPixelSize;
    }

    public static String getAssetText(Context context, String fileName) {
        AssetManager assetManager = context.getAssets();
        String result = null;
        try {
            InputStream input = assetManager.open(fileName);
            result = readFileContent(input);
            input.close();
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return result;
        }
    }

    public static String readFileContent(InputStream input) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(input));
        StringBuilder sb = new StringBuilder();
        while (true) {
            String content = br.readLine();
            if (content != null) {
                sb.append(content.trim());
            } else {
                br.close();
                return sb.toString();
            }
        }
    }
}

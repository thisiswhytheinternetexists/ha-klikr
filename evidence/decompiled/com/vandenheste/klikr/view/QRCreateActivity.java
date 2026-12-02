package com.vandenheste.klikr.view;

import android.graphics.Bitmap;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.utils.BackgroundTools;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.zhy.android.percent.support.PercentRelativeLayout;
import java.util.Hashtable;

/* JADX INFO: loaded from: classes.dex */
public class QRCreateActivity extends BaseActivity {
    private int QR_WIDTH;
    private ImageView iv_qrcode;
    private ImageView left_menu;
    private ImageView right_menu;
    private PercentRelativeLayout rl_container;
    private TextView tv_close;
    private TextView tv_title;

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initPresenter() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initView() {
        setContentView(R.layout.activity_qrcreate);
        this.left_menu = (ImageView) find(R.id.left_menu);
        this.right_menu = (ImageView) find(R.id.right_menu);
        this.rl_container = (PercentRelativeLayout) find(R.id.rl_container);
        this.tv_title = (TextView) find(R.id.tv_title);
        this.iv_qrcode = (ImageView) find(R.id.iv_qrcode);
        this.tv_close = (TextView) find(R.id.tv_close);
        this.tv_title.setText(R.string.home_title);
        this.QR_WIDTH = PreferenceUtils.getScreenWidth(this);
        BackgroundTools.transDark(this.rl_container);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initActionBar() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initListener() {
        this.tv_close.setOnClickListener(this);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initAdapter() {
        String data = getIntent().getStringExtra("data");
        if (data != null) {
            createQRImage(data);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.tv_close /* 2131624140 */:
                finish();
                break;
        }
    }

    public void createQRImage(String url) {
        if (url != null) {
            try {
                if (!"".equals(url) && url.length() >= 1) {
                    Hashtable<EncodeHintType, String> hints = new Hashtable<>();
                    hints.put(EncodeHintType.CHARACTER_SET, "utf-8");
                    BitMatrix bitMatrix = new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, this.QR_WIDTH, this.QR_WIDTH, hints);
                    int[] pixels = new int[this.QR_WIDTH * this.QR_WIDTH];
                    for (int y = 0; y < this.QR_WIDTH; y++) {
                        for (int x = 0; x < this.QR_WIDTH; x++) {
                            if (bitMatrix.get(x, y)) {
                                pixels[(this.QR_WIDTH * y) + x] = -16777216;
                            } else {
                                pixels[(this.QR_WIDTH * y) + x] = -1;
                            }
                        }
                    }
                    Bitmap bitmap = Bitmap.createBitmap(this.QR_WIDTH, this.QR_WIDTH, Bitmap.Config.ARGB_8888);
                    bitmap.setPixels(pixels, 0, this.QR_WIDTH, 0, 0, this.QR_WIDTH, this.QR_WIDTH);
                    this.iv_qrcode.setImageBitmap(bitmap);
                }
            } catch (WriterException e) {
                e.printStackTrace();
            }
        }
    }
}

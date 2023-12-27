package com.redrhino.rrgatekeeper.Activities;

import android.app.Activity;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.redrhino.rrgatekeeper.R;



public class ZoomActivity extends Activity {

    private ScaleGestureDetector mScaleGestureDetector;
    private float mScaleFactor = 1.0f;
    String invite_code = "1234";
    String image,image_share_url;

    ImageView iv_applogo,back;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_zoom);
        back = findViewById(R.id.back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        if(getIntent().getExtras().getString("image")!=null) {
            image = getIntent().getExtras().getString("image");
        }

        iv_applogo = findViewById(R.id.iv_applogo);

        Glide.with(this).load(image) // image url
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)  // any image in case of error
                .into(iv_applogo);  // imageview object



        mScaleGestureDetector = new ScaleGestureDetector(this, new ScaleListener());


    }




    @Override
    public boolean onTouchEvent(MotionEvent motionEvent) {
        mScaleGestureDetector.onTouchEvent(motionEvent);
        return true;
    }

    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector scaleGestureDetector) {
            mScaleFactor *= scaleGestureDetector.getScaleFactor();
            mScaleFactor = Math.max(0.1f,
                    Math.min(mScaleFactor, 10.0f));
            iv_applogo.setScaleX(mScaleFactor);
            iv_applogo.setScaleY(mScaleFactor);
            return true;

        }
    }

}

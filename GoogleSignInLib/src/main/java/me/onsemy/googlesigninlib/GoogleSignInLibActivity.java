// 파일: CustomUnityPlayerActivity.java
package me.onsemy.googlesigninlib;

import android.app.Activity;
import android.content.Intent;

public class GoogleSignInLibActivity extends Activity {
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        // GoogleSignInWrapper에 결과 전달
        GoogleSignInWrapper.onActivityResult(requestCode, resultCode, data);
        super.onActivityResult(requestCode, resultCode, data);
    }
}

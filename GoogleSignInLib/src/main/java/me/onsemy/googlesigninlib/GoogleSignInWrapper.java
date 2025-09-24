// GoogleSignInWrapper.java
package me.onsemy.googlesigninlib;

import android.app.Activity;
import android.content.Intent;
import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.unity3d.player.UnityPlayer;

public class GoogleSignInWrapper {
    public static final int RC_SIGN_IN = 9001;
    private static GoogleSignInClient mGoogleSignInClient;

    // 초기화: webClientId는 Firebase 콘솔에서 발급받은 OAuth 2.0 클라이언트 ID입니다.
    public static void init(Activity activity, String webClientId) {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(activity, gso);
    }

    // 인터랙티브 로그인: 사용자에게 UI를 보여줌
    public static void signIn(Activity activity) {
        if (mGoogleSignInClient == null) {
            UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignInFailed", "Not initialized");
            return;
        }
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        activity.startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    // silent sign‑in: 캐시된 자격 증명이 있다면 UI 없이 로그인 시도
    public static void silentSignIn(Activity activity) {
        if (mGoogleSignInClient == null) {
            UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignInFailed", "Not initialized");
            return;
        }
        Task<GoogleSignInAccount> task = mGoogleSignInClient.silentSignIn();
        if (task.isSuccessful()) {
            // 이미 캐시된 자격 증명이 있어 즉시 결과 반환
            GoogleSignInAccount account = task.getResult();
            if (account != null) {
                String idToken = account.getIdToken();
                UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignInSuccess", idToken);
            } else {
                UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignInFailed", "No account available");
            }
        } else {
            // 비동기적으로 결과 처리
            task.addOnCompleteListener(new OnCompleteListener<GoogleSignInAccount>() {
                @Override
                public void onComplete(Task<GoogleSignInAccount> task) {
                    try {
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        if (account != null) {
                            String idToken = account.getIdToken();
                            UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignInSuccess", idToken);
                        } else {
                            UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignInFailed", "No account available");
                        }
                    } catch (ApiException e) {
                        UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignInFailed", e.getMessage());
                    }
                }
            });
        }
    }

    // 로그아웃: GoogleSignInClient의 signOut 메서드를 호출합니다.
    public static void signOut(Activity activity) {
        if (mGoogleSignInClient == null) {
            UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignOutFailed", "Not initialized");
            return;
        }
        mGoogleSignInClient.signOut().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(Task<Void> task) {
                if (task.isSuccessful()) {
                    UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignOutSuccess", "Sign out successful");
                } else {
                    String errorMessage = (task.getException() != null) ? task.getException().getMessage() : "Sign out failed";
                    UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignOutFailed", errorMessage);
                }
            }
        });
    }

    // onActivityResult 처리 (인터랙티브 로그인 결과)
    public static void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null) {
                    String idToken = account.getIdToken();
                    UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignInSuccess", idToken);
                } else {
                    UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignInFailed", "No account");
                }
            } catch (ApiException e) {
                UnityPlayer.UnitySendMessage("GoogleSignInReceiver", "OnSignInFailed", e.getMessage());
            }
        }
    }
}

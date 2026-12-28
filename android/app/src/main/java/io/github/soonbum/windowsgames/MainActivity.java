package io.github.soonbum.windowsgames;

import android.app.Activity;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowInsets;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;

/** 앱에 담긴 index.html을 인터넷 연결 없이 전체 화면으로 보여 준다. */
public class MainActivity extends Activity {
    private static final String CLOSE_DIALOG_JS =
            "(function () {"
            + "  if (!document.querySelector('#dialog-back.show')) return false;"
            + "  document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));"
            + "  return true;"
            + "})()";

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true); // 지뢰찾기 최고 기록 저장
        settings.setTextZoom(100); // 시스템 글자 크기 때문에 카드와 칸이 깨지지 않게 한다

        FrameLayout root = new FrameLayout(this);
        root.addView(web);
        if (Build.VERSION.SDK_INT >= 35) {
            // Android 15부터는 앱이 상태 표시줄 밑까지 그려지므로 그만큼 비워 둔다.
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        setContentView(root);
        web.loadUrl("file:///android_asset/index.html");
    }

    // 다른 앱으로 나가 있는 동안에는 게임 시간도 멈춘다.
    @Override
    protected void onPause() {
        web.onPause();
        web.pauseTimers();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.resumeTimers();
        web.onResume();
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }

    /** 대화상자가 열려 있으면 닫고, 아니면 진행 중인 판을 남겨 둔 채 앱을 내린다. */
    @Override
    public void onBackPressed() {
        web.evaluateJavascript(CLOSE_DIALOG_JS, closed -> {
            if (!"true".equals(closed)) moveTaskToBack(true);
        });
    }
}

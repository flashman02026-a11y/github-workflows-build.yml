package com.rangolipuzzle.game;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.webkit.JavascriptInterface;
import com.google.android.gms.ads.*;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
public class MainActivity extends Activity {
  private WebView web;
  private RewardedAd ad;
  private boolean earned;
  // Debug builds use Google's test unit; only release builds use the real one
  private static final String TEST_UNIT="ca-app-pub-3940256099942544/5224354917";
  private static final String REAL_UNIT="ca-app-pub-6971995934947919/6330979634";
  private void js(String code){web.evaluateJavascript(code,null);}
  private void loadAd(){
    boolean debug=(getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0;
    RewardedAd.load(this,debug?TEST_UNIT:REAL_UNIT,new AdRequest.Builder().build(),new RewardedAdLoadCallback(){
      @Override public void onAdLoaded(RewardedAd a){ad=a;}
      @Override public void onAdFailedToLoad(LoadAdError e){ad=null;}
    });
  }
  private void showAd(){
    if(ad==null){js("adFail()");loadAd();return;}
    RewardedAd a=ad;ad=null;earned=false;
    a.setFullScreenContentCallback(new FullScreenContentCallback(){
      @Override public void onAdDismissedFullScreenContent(){if(earned)js("adReward()");loadAd();}
      @Override public void onAdFailedToShowFullScreenContent(AdError e){js("adFail()");loadAd();}
    });
    a.show(this,reward->earned=true);
  }
  @Override protected void onCreate(Bundle b){
    super.onCreate(b);
    FrameLayout box=new FrameLayout(this);
    box.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
    web=new WebView(this);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    box.addView(web);
    setContentView(box);
    web.addJavascriptInterface(new Object(){
      @JavascriptInterface public void show(){runOnUiThread(()->showAd());}
    },"RangoliAds");
    MobileAds.setRequestConfiguration(new RequestConfiguration.Builder()
      .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE)
      .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G).build());
    MobileAds.initialize(this,status->runOnUiThread(()->loadAd()));
    web.loadUrl("file:///android_asset/index.html");
  }
  @Override protected void onPause(){super.onPause();web.onPause();web.pauseTimers();}
  @Override protected void onResume(){super.onResume();web.onResume();web.resumeTimers();}
}

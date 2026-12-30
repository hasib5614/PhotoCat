package com.example

import android.app.Activity
import android.os.SystemClock
import android.widget.Toast
import com.google.android.gms.ads.*
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

// PhotoCat AdMob ad unit IDs
private const val OPEN_ID = "ca-app-pub-4311893491170446/1906010277"
private const val TASK_ID = "ca-app-pub-4311893491170446/6583621884"

object Ads {
    private var opening: AppOpenAd? = null
    private var splashEnded = 0L
    private var next: InterstitialAd? = null

    fun start(activity: Activity) {
        MobileAds.initialize(activity)
        AppOpenAd.load(activity, OPEN_ID, AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    opening = ad
                    // Splash already over: still show it if it is only a little late
                    val late = SystemClock.elapsedRealtime() - splashEnded
                    if (splashEnded > 0 && late < 5000) showOpening(activity)
                }
                override fun onAdFailedToLoad(error: LoadAdError) = report(activity, "open", error)
            })
        load(activity)
    }

    // Temporary: shows why an ad did not load
    private fun report(activity: Activity, name: String, error: LoadAdError) {
        Toast.makeText(activity, "Ad $name error ${error.code}: ${error.message}", Toast.LENGTH_LONG).show()
    }

    fun showOpening(activity: Activity) {
        splashEnded = SystemClock.elapsedRealtime()
        opening?.show(activity)
        opening = null
    }

    private fun load(activity: Activity) {
        InterstitialAd.load(activity.applicationContext, TASK_ID, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { next = ad }
                override fun onAdFailedToLoad(error: LoadAdError) = report(activity, "task", error)
            })
    }

    fun afterTask(activity: Activity) {
        val ad = next
        next = null
        ad?.show(activity)
        load(activity)
    }
}

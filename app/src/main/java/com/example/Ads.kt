package com.example

import android.app.Activity
import com.google.android.gms.ads.*
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

// PhotoCat AdMob ad unit IDs
private const val OPEN_ID = "ca-app-pub-4311893491170446/1906010277"
private const val TASK_ID = "ca-app-pub-4311893491170446/6583621884"

object Ads {
    private var opening: AppOpenAd? = null
    private var next: InterstitialAd? = null

    fun start(activity: Activity) {
        MobileAds.initialize(activity)
        AppOpenAd.load(activity, OPEN_ID, AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    opening = ad
                }
            })
        load(activity)
    }

    fun showOpening(activity: Activity) {
        opening?.show(activity)
        opening = null
    }

    private fun load(activity: Activity) {
        InterstitialAd.load(activity.applicationContext, TASK_ID, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { next = ad }
            })
    }

    fun afterTask(activity: Activity) {
        val ad = next
        next = null
        ad?.show(activity)
        load(activity)
    }
}

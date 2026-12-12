package com.xyoye.dandanplay.ui.splash

import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowInsets
import android.view.WindowManager
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.OneShotPreDrawListener
import com.gyf.immersionbar.ImmersionBar
import com.xyoye.common_component.config.AppConfig
import com.xyoye.common_component.utils.TvUi
import com.xyoye.dandanplay.R
import com.xyoye.dandanplay.databinding.ActivitySplashBinding
import com.xyoye.dandanplay.ui.main.MainActivity
import com.xyoye.dandanplay.utils.image_anim.path.TextPathAnimView

/**
 * Created by xyoye on 2020/7/27.
 */

class SplashActivity : AppCompatActivity() {
    private var binding: ActivitySplashBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val television = TvUi.isTelevision(this)
        // Some Leanback boxes don't select values-television resources.
        if (television) setTheme(R.style.TvSplashTheme)
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppConfig.getDarkMode())
        if (television) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            // Submit the logo frame before MainActivity starts building the catalog.
            val decor = window.decorView
            OneShotPreDrawListener.add(decor) {
                decor.post {
                    if (!isFinishing && !isDestroyed) {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    }
                }
            }
            return
        }

        ImmersionBar.with(this)
            .transparentBar()
            .statusBarDarkFont(false)
            .init()
        window.run {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                insetsController?.hide(WindowInsets.Type.statusBars())
            } else {
                addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            }
            statusBarColor = Color.TRANSPARENT
            addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        }

        if (!AppConfig.isShowSplashAnimation()) {
            launchActivity()
            return
        }

        val alphaAnimation = AlphaAnimation(0f, 1f)
        alphaAnimation.apply {
            repeatCount = Animation.ABSOLUTE
            interpolator = LinearInterpolator()
            duration = 2000
        }

        val appName = "${getString(R.string.app_name)} v${packageManager.getPackageInfo(packageName, 0).versionName}"

        val dataBinding = ActivitySplashBinding.inflate(layoutInflater)
        binding = dataBinding
        setContentView(dataBinding.root)
        dataBinding.run {
            lifecycleOwner = this@SplashActivity
            appNameTv.text = appName

            textPathView.setAnimListener(object : TextPathAnimView.AnimListener {
                override fun onStart() {

                }

                override fun onEnd() {
                    textPathView.postDelayed({
                        launchActivity()
                    }, 350)
                }

                override fun onLoop() {

                }
            })
            textPathView.startAnim()
            iconSvgView.start()
            appNameLl.startAnimation(alphaAnimation)
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent?): Boolean {
        return if (event!!.keyCode == KeyEvent.KEYCODE_BACK) {
            true
        } else {
            super.dispatchKeyEvent(event)
        }
    }

    override fun onDestroy() {
        binding?.textPathView?.cancelAnim()
        super.onDestroy()
    }

    private fun launchActivity() {
        val intent = Intent(this@SplashActivity, MainActivity::class.java)
        startActivity(intent)
        overridePendingTransition(R.anim.anim_activity_enter, R.anim.anim_activity_exit)
        finish()
    }
}

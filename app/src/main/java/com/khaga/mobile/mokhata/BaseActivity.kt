package com.khaga.mobile.mokhata

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.khaga.mobile.mokhata.db.MoKhataDatabase


open class BaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
    }
    fun getAppDb(): MoKhataDatabase {
        return MoKhataDatabase.getDataBase(application)
    }
    override fun onStart() {
        super.onStart()
    }

    override fun onUserInteraction() {
        super.onUserInteraction()

    }


    /********** Related to Footer Section *******/
    open fun hideFooter() {
        TODO("Not yet implemented")
    }

    open fun showFooter() {
        TODO("Not yet implemented")
    }

    open fun initFooter() {
        TODO("Not yet implemented")
    }

    open fun setFooterLabels() {
        TODO("Not yet implemented")
    }

    open fun initPushNotification() {
        TODO("Not yet implemented")
    }

    /********** Go to Next Activity *******/
    open fun <T> navToNextActivity(
        activityTo: Class<T>,
        finish: Boolean = false,
        objects: Parcelable? = null
    ) {
        val nextScreenIntent = Intent(this, activityTo)
        objects?.let {
           // nextScreenIntent.putExtra(
             //   Constants.INTENT_COMMUTER_ENROLLMENT_DATA_SENDER,
               // it
            //)
        }
        startActivity(nextScreenIntent)
        if (finish) {
            finish()
        }
    }


    /**
     * Only update Actionbar Label as required
     */
    fun updateActionbarLabel(toolbarHeaderLabelTV: TextView, labelStr: String?) {
        if (toolbarHeaderLabelTV.visibility != View.VISIBLE)
            toolbarHeaderLabelTV.visibility = View.VISIBLE

        toolbarHeaderLabelTV.text = labelStr
    }
    fun updateActionBack(toolbarBackIV: ImageView,visible:Boolean) {
        if(visible) {
            if (toolbarBackIV.visibility != View.VISIBLE) {
                toolbarBackIV.visibility = View.VISIBLE
            }
        }else{
            if (toolbarBackIV.visibility == View.VISIBLE) {
                toolbarBackIV.visibility = View.GONE
            }
        }
    }



    override fun onDestroy() {
        super.onDestroy()
    //    flushMixpanelEvents()
    }

    open fun getCurrentFragmentStackName(): Fragment {
        TODO("Not yet implemented")
    }

    open fun checkRootedOS() {
        TODO("Not yet implemented")
    }

    open fun registerUSBDetection() {
        TODO("Not yet implemented")
    }

    open fun showHideProgressBar() {
        TODO("Not yet implemented")
    }


}
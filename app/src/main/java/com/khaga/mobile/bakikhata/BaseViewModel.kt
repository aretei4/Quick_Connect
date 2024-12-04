package com.khaga.mobile.bakikhata


import android.content.Context
import android.view.View
import androidx.lifecycle.ViewModel


open class BaseViewModel : ViewModel() {

lateinit var view: View
    lateinit var context:Context
    open fun setView(view:View,context:Context){
        this.view = view
        this.context = context
    }

}
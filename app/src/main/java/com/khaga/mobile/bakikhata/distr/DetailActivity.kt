package com.khaga.mobile.bakikhata.distr

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.khaga.mobile.bakikhata.R
import com.khaga.mobile.bakikhata.api.PicklistItem

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_picklist_details)

        val json = intent.getStringExtra("item")
        val item = Gson().fromJson(json, PicklistItem::class.java)
/*
        findViewById<TextView>(R.id.txtDetailPicklistNo).text = "Picklist No: ${item.picklistNo}"
        findViewById<TextView>(R.id.txtDetailCustNo).text = "Customer No: ${item.customerNo}"
        findViewById<TextView>(R.id.txtDetailCustDesc).text = "Customer: ${item.custDesc}"
        findViewById<TextView>(R.id.txtDetailNetValue).text = "Net Value: ₹${item.netValue}"
        */

    }
}

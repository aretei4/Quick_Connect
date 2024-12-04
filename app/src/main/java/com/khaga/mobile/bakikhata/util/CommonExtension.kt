package com.khaga.mobile.bakikhata.util

import android.app.Activity
import android.app.DatePickerDialog
import android.graphics.Color
import android.view.View
import android.widget.TextView
import com.google.android.material.snackbar.Snackbar
import com.khaga.mobile.bakikhata.R
import java.util.*


fun Activity.showErrorMessage(view: View, message:String){
    val snackBar = Snackbar.make(
        view, message,
        Snackbar.LENGTH_LONG
    ).setAction("DISMISS",null)
    val snackBarView = snackBar.view
    snackBarView.setBackgroundColor(Color.BLACK)
    val textView = snackBarView.findViewById(com.google.android.material.R.id.snackbar_text) as TextView
    textView.setTextColor(Color.YELLOW)
    snackBar.show()
}
fun Activity.openDatePicker(tvText: TextView) {
    //String monthStr = month < 10 ? "0"+month : String.valueOf(month);
    var date = ""
    val c = Calendar.getInstance()
    val year = c.get(Calendar.YEAR)
    val month = c.get(Calendar.MONTH)
    val day = c.get(Calendar.DAY_OF_MONTH)
    var dpd = DatePickerDialog(
        this, R.style.DatePickerDialogTheme,
        DatePickerDialog.OnDateSetListener { _, mYear, mMonth, mDay ->
            val mmMonth = mMonth + 1
            if (mmMonth < 10 && mDay < 10) {
                date = "0$mDay/0$mmMonth/$mYear"
            } else if (mmMonth < 10 && mDay > 10) {
                date = "$mDay/0$mmMonth/$mYear"
            } else if (mmMonth > 10 && mDay < 10) {
                date = "0$mDay/$mmMonth/$mYear"
            } else {
                date = "$mDay/$mmMonth/$mYear"
            }
            tvText.text = date
            //   editText.setText(date)
        }, year, month, day
    )
    dpd.show()
}
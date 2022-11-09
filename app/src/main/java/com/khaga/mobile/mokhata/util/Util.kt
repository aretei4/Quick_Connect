package com.khaga.mobile.mokhata.util


import android.app.Activity
import android.app.job.JobScheduler
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.SpannableString
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.util.Base64
import android.view.View
import java.security.*
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern
import javax.crypto.BadPaddingException
import javax.crypto.Cipher
import javax.crypto.IllegalBlockSizeException
import javax.crypto.NoSuchPaddingException
import javax.crypto.spec.SecretKeySpec

object Util {

    private const val lightMode = "light"
    private const val darkMode = "dark"
    private const val batterySaverMode = "battery"
    private const val default = "default"
    private const val jobID = 0
    private const val tokenRefreshJobID = 1
    fun formatDate():String{
        val format = SimpleDateFormat("ddMMyyyy")
        return format.format(Date())
    }

    fun amountFormatter(value: String): String {
        if (value.isNotEmpty()) {
            val formattedAmount = StringBuilder()
            val valueStr: String = if (value.contains('.')) {
                value.substring(0, value.indexOf('.'))
            } else {
                value
            }
            var count = 0
            for (n in valueStr.reversed()) {
                if (count > 1 && count % 2 > 0 && !n.equals('$', true))
                    formattedAmount.append(",")
                formattedAmount.append(n)
                count++
            }
            formattedAmount.reverse()
            if (!formattedAmount.contains('$')) {
                formattedAmount.insert(0, '$')
            }
            if (value.contains('.')) {
                formattedAmount.append(value.substring(value.indexOf('.')))
            }
            return formattedAmount.toString()
        }
        return ""
    }

    fun getDeviceID(context: Context): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )
    }



    /*********************** Generate RedirectURI for MFA *************************/
    fun generateBase64(activity: Activity?) {
        val packageName = activity!!.packageName
        try {
            val info = activity.packageManager
                .getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            for (signature in info.signatures) {
                val messageDigest =
                    MessageDigest.getInstance("SHA")
                messageDigest.update(signature.toByteArray())
                val signatureHash = Base64.encodeToString(
                    messageDigest.digest(),
                    Base64.NO_WRAP
                )
                val builder = Uri.Builder()
                val uri = builder.scheme("msauth")
                    .authority(packageName)
                    .appendPath(signatureHash)
                    .build()

            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }





    fun appentFlotingPointNumber(amount: String = ""): String {
        if (amount.contains("."))
            return amount;
        else {
            return amount.plus(".00")
        }
    }


    /************** Check Internet Connection Mobile or WIFI***********************/
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val capabilities =
                connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
            if (capabilities != null) {
                when {
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                        return true
                    }
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                        return true
                    }
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> {
                        return true
                    }
                }
            }
        } else {
            val activeNetworkInfo = connectivityManager.activeNetworkInfo
            if (activeNetworkInfo != null && activeNetworkInfo.isConnected) {
                return true
            }
        }
        return false
    }

    fun reformatToDecimal(value: String): String {
        return if (value.isNotEmpty()) {
            val i = value.toDouble()
            ((i / 100)).toBigDecimal().toPlainString()
        } else
            ""
    }



    fun addDollarFormat(amount: String): String {
        return if (!amount.contains('$')) "$" + amount else amount
    }

    fun convertToDecimalFormat(amount: String): String {
        val df = DecimalFormat("0.00")
        return df.format(amount.toFloat())
    }

    fun returnZeroForEmptyString(value: String): String {
        return if (value != null && value.isNotEmpty()) value else "0"
    }

    fun getDeviceName(): String {
        val manufacturer = Build.MANUFACTURER
        val model = Build.MODEL
        return if (model.toLowerCase().startsWith(manufacturer.toLowerCase())) {
            capitalize(model)
        } else {
            capitalize(manufacturer) + " " + model
        }
    }

    private fun capitalize(str: String): String {
        if (str.isEmpty()) {
            return ""
        }
        val first = str[0]
        return if (Character.isUpperCase(first)) {
            str
        } else {
            Character.toUpperCase(first).toString() + str.substring(1)
        }
    }




    fun stopJobService(context: Context, id: Int)// Later place it on logout.
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {

            with(
                context.applicationContext.getSystemService(Context.JOB_SCHEDULER_SERVICE)
                        as JobScheduler
            ) {
                cancel(id)
            }
        }
    }


    fun getDateDiff(format: SimpleDateFormat, currDate: String, lastDate: String): Long {
        return TimeUnit.DAYS.convert(
            format.parse(lastDate).time - format.parse(currDate).time,
            TimeUnit.MILLISECONDS
        )
    }



    fun isPhoneNumberExist(msg: String): String {
        val builder: StringBuilder =
            getDataByRegex(msg, "(\\+\\d+\\s)?\\(?\\d+\\)?[\\s.-]?(\\d+)?[\\s.-]\\d+[\\s.-]\\d+[ ]")
        return builder.toString()
    }

    fun isTTYNumberExist(msg: String): String {
        if (msg.contains("TTY:")) {
            val builder = getDataByRegex(msg, "\\(TTY:(.*?)\\)")
            if (isEmptyString(builder.toString()))
                return builder.substring(6, builder.length - 1)
        }
        return ""
    }

    fun getDataByRegex(msg: String, regex: String?): StringBuilder {
        val builder = StringBuilder()
        try {
            val p = Pattern.compile(regex)
            val m = p.matcher(msg)
            while (m.find()) {
                builder.append(returnSubString(msg, m.start(), m.end()))
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
        return builder
    }

    fun returnSubString(msg: String, startIndex: Int, endIndex: Int): String? {
        var returnValue = ""
        if (msg.isNotEmpty()) {
            try {
                returnValue = msg.substring(startIndex, endIndex)
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }
        return returnValue.trim { it <= ' ' }
    }

    fun isEmptyString(str: String?): Boolean {
        return str != null && str != ""
    }







    fun getOneTimeString(n: Int): String {
        val charSet = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz@#$*!-)(<>?]["
        val secRnd = SecureRandom()
        val sb = StringBuilder(n)
        for (i in 0 until n) sb.append(charSet[secRnd.nextInt(charSet.length)])
        return sb.toString()
    }


    /************* Doing Ecryption to Send UserName **************** */
    fun encodeToString(encVal: ByteArray?): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            java.util.Base64.getEncoder().encodeToString(encVal)
        } else {
            Base64.encodeToString(encVal, Base64.DEFAULT)
        }
    }



    fun transFormat(oldDate: Long?, formatter: String) : String {
        val date = Date()
        date.time = oldDate!!
        val newDate = SimpleDateFormat(formatter).format(date)
        return newDate.toString()
    }



    fun getDayOfMonth(date: String, formatter: String) : String {
        val simpleDateFormat = SimpleDateFormat(formatter)
        val newDate = simpleDateFormat.parse(date)
        val calendar = Calendar.getInstance()
        calendar.time = newDate
        return calendar.get(Calendar.DAY_OF_MONTH).toString()
    }




    fun compareTwoDates(date: Date): Boolean {
        val currentDate = Calendar.getInstance().time
        return currentDate == date || currentDate.after(date)
    }

    fun getCurrentDate(): Date {
        return Calendar.getInstance().time
    }



    fun getDateInMilliSec(dateFormat:String,dtValue:String):Long{

        var createDt:Date
        var longTime:Long
        var createDtFormat:SimpleDateFormat  = SimpleDateFormat(dateFormat)
        createDt = createDtFormat.parse(dtValue)
        longTime = createDt.time
        return longTime
    }

    fun getTktDateFormat(dateFormat:String,dtValue:String):String{

        var createDt:Date
        var createDtFormat:SimpleDateFormat  = SimpleDateFormat(dateFormat)
        createDt = createDtFormat.parse(dtValue)
        createDtFormat = SimpleDateFormat("dd/MM/yy | hh:mm aaa")
        val newDate = createDtFormat.format(createDt)

        return newDate
    }

fun getInterestDate(inputDate:String):String {
    if(!(inputDate.isNullOrEmpty())) {
        var date: Date? = SimpleDateFormat(Constants.DATE_FORMAT).parse(inputDate)
        var cal: Calendar = Calendar.getInstance()
        cal.time = date!!
        cal.add(1, Calendar.MINUTE)
        return cal.timeInMillis.toString()
    }
    return inputDate

    }

    fun checkInterst(inputDate:String):Boolean{
       if(!(inputDate.isNullOrEmpty())){
               val date: Date = Date()
               var cal: Calendar = Calendar.getInstance()
               cal.time = date!!
               var curTime: Long = cal.timeInMillis
               val inputTime = inputDate.toLong()
             //  if (curTime > inputTime) {
                   return true
              // }
           }
        return false
    }
    fun parseDouble(toValue:String):Double{
       try {
           if (toValue!!.isNotEmpty()) {
               return toValue.toDouble()
           } else {
               return 0.00
           }
       }catch (e:Exception){
           return 0.00
       }
    }
}
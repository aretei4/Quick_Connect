package com.khaga.mobile.bakikhata.util

import com.khaga.mobile.bakikhata.contact.ContactInfo
import com.khaga.mobile.bakikhata.model.AccountModel

class UserDetails {
    companion object{
        var userLoginId: Int = 0
        var userMobileNo: String = ""
        var transMobileNo: String = ""
        var transName: String = ""
        var deviceId: String = ""
        var ACC_ID: Int = 0
        var BUSINESS_ID: String = "02"
        var ACC_NAME: String = ""
        var ACC_MOBILENO: String = ""
        var SLECTED_ACC:AccountModel ? = null
        var SLECTED_CONTACT:ContactInfo ? = null
        var ACC_GIVEN_AMT:Double? = 0.00
        var ACC_TAKEN_AMT:Double? = 0.00
        var ACC_TOTAL_AMT:Double? = 0.00
        fun resetAccount(){
            ACC_ID = 0
            ACC_NAME= ""
            ACC_MOBILENO = ""
            ACC_GIVEN_AMT = 0.00
            ACC_TAKEN_AMT = 0.00
            ACC_TOTAL_AMT = 0.00
        }
    }

}
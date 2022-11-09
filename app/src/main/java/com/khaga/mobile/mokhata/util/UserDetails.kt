package com.khaga.mobile.mokhata.util

import com.khaga.mobile.mokhata.contact.ContactInfo
import com.khaga.mobile.mokhata.model.AccountModel

class UserDetails {
    companion object{
        var userLoginId: Int = 0
        var userMobileNo: String = ""
        var transMobileNo: String = ""
        var transName: String = ""
        var deviceId: String = ""
        var ACC_ID: Int = 0
        var ACC_NAME: String = ""
        var ACC_MOBILENO: String = ""
        var SLECTED_ACC:AccountModel ? = null
        var SLECTED_CONTACT:ContactInfo ? = null
    }
}
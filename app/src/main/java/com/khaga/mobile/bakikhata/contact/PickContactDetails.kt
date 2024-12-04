package com.khaga.mobile.bakikhata.contact

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.provider.ContactsContract
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.khaga.mobile.bakikhata.util.Constants.Companion.CONTACT_PERMISSION_CODE
import com.khaga.mobile.bakikhata.util.Constants.Companion.CONTACT_PICK_CODE


fun Activity.checkContactPermission(): Boolean{
    //check if permission was granted/allowed or not, returns true if granted/allowed, false if not
    return  ContextCompat.checkSelfPermission(
        this,
        android.Manifest.permission.READ_CONTACTS
    ) == PackageManager.PERMISSION_GRANTED
}

fun Activity.requestContactPermission(){
    //request the READ_CONTACTS permission
    val permission = arrayOf(Manifest.permission.READ_CONTACTS)
    ActivityCompat.requestPermissions(this, permission, CONTACT_PERMISSION_CODE)
}

fun Activity.pickContact(){
    //intent ti pick contact
    val intent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
    startActivityForResult(intent, CONTACT_PICK_CODE)
}

@SuppressLint("Range")
fun Activity.parseContactDetails(data: Intent?):ContactInfo{

    val cursor1: Cursor
    val cursor2: Cursor?
    var contactName:String = "";
    var contactNumber:String = "";
    //get data from intent
    val uri = data!!.data
    cursor1 = contentResolver.query(uri!!, null, null, null, null)!!
    if (cursor1.moveToFirst()) {
        //get contact details
        val contactId = cursor1.getString(cursor1.getColumnIndex(ContactsContract.Contacts._ID))
        contactName =
            cursor1.getString(cursor1.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME))
        val contactThumbnail =
            cursor1.getString(cursor1.getColumnIndex(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI))
        val idResults =
            cursor1.getString(cursor1.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER))
        val idResultHold = idResults.toInt()
        if (idResultHold == 1) {
            cursor2 = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null,
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + contactId,
                null,
                null
            )
            //a contact may have multiple phone numbers
            while (cursor2!!.moveToNext()) {
                //get phone number
                contactNumber =
                    cursor2.getString(cursor2.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER))
                Log.d("CommonExtension ","%%%%%%%%%%%%%%%%%%%%%  "+contactNumber);

            }
            cursor2.close()
        }
        cursor1.close()



    }
    val contactInfo  = ContactInfo(contactName,contactNumber)
    return  contactInfo;
}
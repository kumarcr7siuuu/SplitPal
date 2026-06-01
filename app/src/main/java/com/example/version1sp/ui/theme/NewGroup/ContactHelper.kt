package com.example.version1sp.ui.theme.NewGroup

import android.content.Context
import android.provider.ContactsContract

object ContactHelper {

    fun getContacts(context: Context): List<member> {
        val contactsMap = mutableMapOf<String, member>()

        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )

        val sortOrder = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"

        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (cursor.moveToNext()) {
                val name = if (nameIndex >= 0) cursor.getString(nameIndex) else null
                val rawNumber = if (numberIndex >= 0) cursor.getString(numberIndex) else null

                if (!name.isNullOrBlank() && !rawNumber.isNullOrBlank()) {

                    // 1. Remove all non-numeric characters (spaces, dashes, (), +)
                    val digitsOnly = rawNumber.replace(Regex("\\D"), "")

                    // 2. Extract only the last 10 digits (Standard Indian Mobile Length)
                    // This prevents double country codes if the contact is already saved as 9188...
                    val cleanNumber = if (digitsOnly.length >= 10) {
                        digitsOnly.takeLast(10)
                    } else {
                        digitsOnly // Keep original if it's a short code or landline without area code
                    }

                    // 3. Apply your specific format: "+91-XXXXXXXXXX"
                    val formattedNumber = "+91-$cleanNumber"

                    // Use cleanNumber as key to dedupe, but save formattedNumber in the object
                    if (!contactsMap.containsKey(cleanNumber)) {
                        contactsMap[cleanNumber] = member(
                            name = name.trim(),
                            id = formattedNumber // <--- PASS THE FORMATTED NUMBER HERE
                        )
                    }
                }
            }
        }

        return contactsMap.values.sortedBy { it.name.lowercase() }
    }
}
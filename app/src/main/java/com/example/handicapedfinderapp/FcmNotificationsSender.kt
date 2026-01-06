package com.example.handicapedfinderapp

import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class FcmNotificationsSender(private val userToken: String, private val title: String, private val body: String) {

    // TODO: Replace with your actual Firebase Cloud Messaging Server Key from Firebase Console -> Project Settings -> Cloud Messaging
    private val fcmServerKey = "YOUR_SERVER_KEY_HERE" 
    private val fcmUrl = "https://fcm.googleapis.com/fcm/send"

    fun sendNotifications() {
        Thread {
            try {
                val url = URL(fcmUrl)
                val conn = url.openConnection() as HttpURLConnection
                conn.useCaches = false
                conn.doInput = true
                conn.doOutput = true
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Authorization", "key=$fcmServerKey")

                val mainObj = JSONObject()
                mainObj.put("to", userToken)
                
                val notiObj = JSONObject()
                notiObj.put("title", title)
                notiObj.put("body", body)
                
                // data payload is often useful for background processing
                val dataObj = JSONObject()
                dataObj.put("title", title)
                dataObj.put("body", body)

                mainObj.put("notification", notiObj)
                mainObj.put("data", dataObj)

                val os = OutputStreamWriter(conn.outputStream)
                os.write(mainObj.toString())
                os.flush()
                os.close()

                val responseCode = conn.responseCode
                // Debugging: println("FCM Response Code: $responseCode")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }
}

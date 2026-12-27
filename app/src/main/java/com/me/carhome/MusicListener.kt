package com.me.carhome

import android.service.notification.NotificationListenerService

// Android only lets an app see what is playing if it has a notification listener.
// This one reads no notifications.
class MusicListener : NotificationListenerService()

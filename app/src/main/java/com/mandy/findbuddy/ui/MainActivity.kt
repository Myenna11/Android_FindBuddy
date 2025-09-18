// MainActivity.kt
package com.mandy.findbuddy.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity          // ← 改这里
import com.mandy.findbuddy.ui.nav.FindBuddyNav
import androidx.compose.material3.MaterialTheme

class MainActivity : AppCompatActivity() {             // ← 改这里
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { FindBuddyNav() } }
    }
}

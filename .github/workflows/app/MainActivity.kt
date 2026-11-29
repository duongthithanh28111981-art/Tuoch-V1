package com.mrdon.touchboost

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var btnToggle: Button
    private lateinit var tvStatus: TextView
    private var optimized = false

    // Các setting hệ thống liên quan đến độ nhạy cảm ứng (an toàn, có thể khôi phục)
    private val touchKeys = listOf(
        "pointer_speed",
        "touch_exploration_enabled"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnToggle = findViewById(R.id.btnToggle)
        tvStatus = findViewById(R.id.tvStatus)

        optimized = prefs.getBoolean(KEY_STATE, false)
        updateUi()

        btnToggle.setOnClickListener {
            if (!Settings.System.canWrite(this)) {
                askWriteSettings()
                return@setOnClickListener
            }
            optimized = !optimized
            applyOptimization(optimized)
            prefs.edit().putBoolean(KEY_STATE, optimized).apply()
            updateUi()
            Toast.makeText(
                this,
                if (optimized) "Đã bật tối ưu" else "Đã tắt tối ưu",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun updateUi() {
        btnToggle.text = if (optimized) "TẮT TỐI ƯU" else "BẬT TỐI ƯU"
        tvStatus.text = if (optimized) "Trạng thái: ĐANG TỐI ƯU" else "Trạng thái: BÌNH THƯỜNG"
    }

    private fun askWriteSettings() {
        Toast.makeText(this, "Cần cấp quyền Ghi cài đặt hệ thống", Toast.LENGTH_LONG).show()
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
        intent.data = Uri.parse("package:$packageName")
        startActivity(intent)
    }

    private fun applyOptimization(enable: Boolean) {
        try {
            // Lưu giá trị gốc lần đầu
            if (enable && !prefs.getBoolean(KEY_SAVED, false)) {
                val editor = prefs.edit()
                for (k in touchKeys) {
                    val v = try { Settings.System.getInt(contentResolver, k) } catch (e: Exception) { -1 }
                    editor.putInt("orig_$k", v)
                }
                editor.putBoolean(KEY_SAVED, true).apply()
            }

            if (enable) {
                // Tăng tốc độ con trỏ cảm ứng (giá trị cao = nhạy hơn)
                try { Settings.System.putInt(contentResolver, "pointer_speed", 3) } catch (_: Exception) {}
            } else {
                // Khôi phục giá trị gốc
                if (prefs.getBoolean(KEY_SAVED, false)) {
                    for (k in touchKeys) {
                        val v = prefs.getInt("orig_$k", -1)
                        if (v != -1) {
                            try { Settings.System.putInt(contentResolver, k, v) } catch (_: Exception) {}
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private val prefs by lazy { getSharedPreferences("tb_prefs", MODE_PRIVATE) }

    companion object {
        const val KEY_STATE = "optimized"
        const val KEY_SAVED = "orig_saved"
    }
}

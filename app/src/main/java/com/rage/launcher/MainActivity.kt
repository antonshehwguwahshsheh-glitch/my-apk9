package com.rage.launcher

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var etCsDir: EditText
    private lateinit var etIp: EditText
    private lateinit var etPort: EditText
    private lateinit var tvLog: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etCsDir = findViewById(R.id.etCsDir)
        etIp = findViewById(R.id.etIp)
        etPort = findViewById(R.id.etPort)
        tvLog = findViewById(R.id.tvLog)

        findViewById<Button>(R.id.btnStart).setOnClickListener { runInject() }
    }

    private fun runInject() {
        val cs = etCsDir.text.toString().trim()
        val ip = etIp.text.toString().trim()
        val port = etPort.text.toString().trim()

        if (cs.isEmpty()) {
            toast("Укажи путь к cstrike")
            return
        }

        val dir = File(filesDir, "assets").apply { mkdirs() }

        listOf("inject.sh", "rage_site.amxx", "rage_site.cfg").forEach { name ->
            assets.open(name).use { input ->
                File(dir, name).outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        File(dir, "inject.sh").setExecutable(true)

        val script = File(dir, "inject.sh").absolutePath
        val cmd = "sh \"$script\" \"$cs\" \"${dir.absolutePath}\" \"$ip\" \"$port\""

        log("[RAGE] su -> $cmd")
        val out = su(cmd)
        log(out)
    }

    private fun su(cmd: String): String {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
            val stdout = p.inputStream.bufferedReader().readText()
            val stderr = p.errorStream.bufferedReader().readText()
            p.waitFor()
            if (stderr.isNotEmpty()) "$stdout\nERR: $stderr" else stdout
        } catch (e: Exception) {
            "ERR: ${e.message}"
        }
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun log(s: String) {
        tvLog.append("$s\n")
    }
}

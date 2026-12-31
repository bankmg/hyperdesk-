package dev.hyperdesk

import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import dev.hyperdesk.shell.ShellClient
import rikka.shizuku.Shizuku

/** Starts the window helper through Shizuku instead of the app's own debugging connection. */
object ShizukuStart {
    @Volatile private var busy = false

    fun running(): Boolean = try { Shizuku.pingBinder() } catch (_: Throwable) { false }

    fun ready(): Boolean = running() &&
        try { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED } catch (_: Throwable) { false }

    fun run(ctx: Context) {
        val app = ctx.applicationContext
        if (!running()) { Adb.note("เปิดแอป Shizuku และกด Start ก่อน"); return }
        if (!ready()) {
            Adb.note("กดอนุญาตในหน้าต่าง Shizuku แล้วกดปุ่มนี้อีกครั้ง")
            try { Shizuku.requestPermission(1) } catch (t: Throwable) { Adb.note(t.message ?: t.toString()) }
            return
        }
        if (busy) return
        busy = true
        Thread {
            try {
                val pkg = app.packageName
                if (!Sys.canWrite(app)) sh("pm grant $pkg android.permission.WRITE_SECURE_SETTINGS")
                Thread.sleep(400)
                if (Sys.canWrite(app)) {
                    Sys.enableFlags(app)
                    if (Sys.serviceOn(app)) Sys.ensureServiceBound(app) else Sys.enableService(app)
                }
                sh("cmd notification allow_listener $pkg/${NotifService::class.java.name}")
                sh("dumpsys deviceidle whitelist +$pkg")
                if (!ShellClient.connected) {
                    sh("killall hyperdesk_shell 2>/dev/null; sleep 0.3; " +
                        "CLASSPATH=${app.packageCodePath} setsid nohup app_process /system/bin --nice-name=hyperdesk_shell " +
                        "dev.hyperdesk.shell.ShellServer ${Process.myUid()} </dev/null >/data/local/tmp/hyperdesk.log 2>&1 & sleep 0.5")
                }
                Adb.note("สั่งเริ่มตัวช่วยผ่าน Shizuku แล้ว")
            } catch (t: Throwable) {
                Adb.note("Shizuku: " + (t.message ?: t.toString()).take(160))
            } finally {
                busy = false
            }
        }.start()
    }

    /** newProcess is not public in the Shizuku API, so it is reached by reflection. */
    private fun sh(cmd: String) {
        val m = Shizuku::class.java.getDeclaredMethod(
            "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java,
        )
        m.isAccessible = true
        (m.invoke(null, arrayOf("sh", "-c", cmd), null, null) as java.lang.Process).waitFor()
    }
}

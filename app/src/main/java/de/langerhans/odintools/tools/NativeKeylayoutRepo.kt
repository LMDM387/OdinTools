package de.langerhans.odintools.tools

import android.util.Log
import javax.inject.Inject

/**
 * Installs a key layout override under /data/system/devices so that the vendor
 * controller emits SYSRQ when M1 is remapped to KEYCODE_VOLUME_UP (24).
 *
 * Nothing under /system is touched; removing the files and rebooting restores
 * the stock behaviour.
 */
class NativeKeylayoutRepo @Inject constructor(
    private val executor: ShellExecutor,
) {

    fun isInstalled(): Boolean {
        return listOf(IDC_0111, IDC_0112, KL_0111, KL_0112).all { path ->
            executor.executeAsRoot("test -f $path && echo OK").getOrNull()?.contains("OK") == true
        }
    }

    fun install(): Boolean {
        val steps = listOf(
            "mkdir -p $IDC_DIR $KEYLAYOUT_DIR && echo OK",
            "cat $SYSTEM_KL_0111 > $KL_0111 && echo OK",
            "cat $SYSTEM_KL_0112 > $KL_0112 && echo OK",
            "sed -i 's/^key 0x72.*/key 0x72  SYSRQ/' $KL_0111 $KL_0112 && echo OK",
            "sed -i 's/^key 0x73.*/key 0x73  SYSRQ/' $KL_0111 $KL_0112 && echo OK",
            "echo 'keyboard.layout = odin_sysrq_0111' > $IDC_0111 && echo OK",
            "echo 'keyboard.layout = odin_sysrq_0112' > $IDC_0112 && echo OK",
            "chown -R system:system $BASE_DIR; echo OK",
            "chmod 644 $IDC_0111 $IDC_0112 $KL_0111 $KL_0112; echo OK",
            "restorecon -R $BASE_DIR; echo OK",
            "settings put system remap_custom_to_m1_value $M1_KEYCODE && echo OK",
        )
        return runSteps(steps)
    }

    fun uninstall(): Boolean {
        return runSteps(
            listOf(
                "rm -f $IDC_0111 $IDC_0112 $KL_0111 $KL_0112 && echo OK",
                "settings put system remap_custom_to_m1_value $DEFAULT_M1_KEYCODE && echo OK",
            ),
        )
    }

    fun reboot() {
        executor.executeAsRoot("reboot")
    }

    private fun runSteps(steps: List<String>): Boolean {
        for (command in steps) {
            val output = executor.executeAsRoot(command).getOrNull()
            Log.i(TAG, "${command.take(72)} -> $output")
            if (output?.contains("OK") != true) {
                return false
            }
        }
        return true
    }

    companion object {
        private const val TAG = "OdinToolsKL"
        private const val BASE_DIR = "/data/system/devices"
        private const val IDC_DIR = "$BASE_DIR/idc"
        private const val KEYLAYOUT_DIR = "$BASE_DIR/keylayout"

        private const val SYSTEM_KL_0111 = "/system/usr/keylayout/Vendor_2020_Product_0111.kl"
        private const val SYSTEM_KL_0112 = "/system/usr/keylayout/Vendor_2020_Product_0112.kl"
        private const val KL_0111 = "$KEYLAYOUT_DIR/odin_sysrq_0111.kl"
        private const val KL_0112 = "$KEYLAYOUT_DIR/odin_sysrq_0112.kl"
        private const val IDC_0111 = "$IDC_DIR/Vendor_2020_Product_0111.idc"
        private const val IDC_0112 = "$IDC_DIR/Vendor_2020_Product_0112.idc"

        /** KEYCODE_VOLUME_UP, accepted by the vendor remapper. */
        const val M1_KEYCODE = 24

        /** KEYCODE_BUTTON_C, the stock M1 key code. */
        const val DEFAULT_M1_KEYCODE = 98
    }
}

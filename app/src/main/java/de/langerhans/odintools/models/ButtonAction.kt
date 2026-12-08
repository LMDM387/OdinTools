package de.langerhans.odintools.models

/**
 * Actions that can be bound to the M1/M2 buttons by OdinTools itself.
 *
 * [NONE] and [CUSTOM] leave the buttons alone; the vendor remap setting decides
 * what they emit. [SCREENSHOT] and [APP_SWITCH] are handled in
 * ForegroundAppWatcherService via the accessibility key filter.
 */
enum class ButtonAction(val id: String) {
    NONE("none"),
    SCREENSHOT("screenshot"),
    APP_SWITCH("app_switch"),
    CUSTOM("custom"),
    ;

    companion object {
        fun getById(id: String?): ButtonAction = entries.firstOrNull { it.id == id } ?: NONE
    }
}

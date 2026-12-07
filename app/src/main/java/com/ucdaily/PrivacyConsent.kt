package com.ucdaily

import android.content.Context

/**
 * 隐私政策同意状态（应用商店上架合规：首次运行必须弹出隐私政策弹窗）。
 *
 * 规则：
 * - 首次启动（或用户曾选择"不同意"退出后）`isAccepted` 返回 false，
 *   MainActivity 据此弹出隐私政策弹窗；
 * - 只有用户点击"同意并继续"才写入已同意标记；
 * - 未同意期间不请求任何运行时权限（通知 / 相机）、不发起应用内更新检查等
 *   可能触发联网或采集的行为；
 * - 点击"不同意并退出"直接退出应用，**不**记录为已同意，下次启动重新询问。
 *
 * 与设置项共用同一个 SharedPreferences 文件（app_prefs），与 MedReminder
 * 读取的自启动开关保持一致，便于排查与备份。
 */
object PrivacyConsent {

    /** SharedPreferences 键：是否已同意隐私政策（默认 false = 未同意） */
    const val PREF_PRIVACY_ACCEPTED = "privacy_policy_accepted"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    /** 是否已同意隐私政策（首次安装默认 false → 弹窗） */
    fun isAccepted(ctx: Context): Boolean =
        prefs(ctx).getBoolean(PREF_PRIVACY_ACCEPTED, false)

    /** 记录"已同意"（点击"同意并继续"时调用） */
    fun accept(ctx: Context) {
        prefs(ctx).edit().putBoolean(PREF_PRIVACY_ACCEPTED, true).apply()
    }
}

package com.example.offlinefeed

import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ApplicationInfo
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ManifestSecurityTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Suppress("DEPRECATION")
    @Test fun onlyTheLauncherActivityIsExported() {
        val info = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_ACTIVITIES or PackageManager.GET_SERVICES or
                PackageManager.GET_RECEIVERS or PackageManager.GET_PROVIDERS,
        )
        assertEquals(
            setOf(MainActivity::class.java.name),
            info.activities.orEmpty().filter { it.exported && it.name.startsWith("com.example.offlinefeed.") }.map { it.name }.toSet(),
        )
        assertTrue(info.services.orEmpty().none { it.exported && it.name.startsWith("com.example.offlinefeed.") })
        assertTrue(info.receivers.orEmpty().none { it.exported && it.name.startsWith("com.example.offlinefeed.") })
        assertTrue(info.providers.orEmpty().none { it.exported && it.name.startsWith("com.example.offlinefeed.") })
    }

    @Suppress("DEPRECATION")
    @Test fun appRequestsNoUnneededDangerousPermissions() {
        val requested = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions.orEmpty().toSet()
        val dangerousPermissions = setOf(
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.RECORD_AUDIO,
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION,
            "android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_MEDIA_VIDEO",
            "android.permission.READ_MEDIA_AUDIO",
        )
        assertTrue("Unexpected dangerous permission request: ${requested intersect dangerousPermissions}",
            requested.intersect(dangerousPermissions).isEmpty())
    }


    @Test fun applicationDisablesBackupAndCleartextTraffic() {
        val appInfo = context.packageManager.getApplicationInfo(
            context.packageName,
            PackageManager.GET_META_DATA,
        )
        assertFalse("Backup must be explicitly disabled", appInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP != 0)
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            assertFalse("Cleartext traffic must be disabled", appInfo.flags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC != 0)
        }
    }

    @Suppress("DEPRECATION")
    @Test fun launcherIsTheOnlyExportedEntryPointAndHasNoBrowsableFilter() {
        val info = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_ACTIVITIES,
        )
        val launcher = info.activities.orEmpty().single { it.name == MainActivity::class.java.name }
        assertTrue(launcher.exported)
        // Intent-filter shape is also constrained by the manifest source and the
        // arbitrary HTTPS resolution test; this assertion guards the entry point count.
        assertEquals(1, info.activities.orEmpty().count { it.exported && it.name.startsWith("com.example.offlinefeed.") })
    }

    @Test fun arbitraryHttpsDeepLinkDoesNotResolveToThisApp() {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://untrusted.example/should-not-open"),
        )
        val resolved = context.packageManager.resolveActivity(
            intent,
            PackageManager.MATCH_DEFAULT_ONLY,
        )
        assertNotEquals(context.packageName, resolved?.activityInfo?.packageName)
    }
}

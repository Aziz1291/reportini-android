package com.aziz.reportini;

import android.content.pm.PackageManager;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PermissionCheckTest {

    @Test
    public void hasGrantedPermission_returnsTrueWhenCoarseOnlyGranted() {
        int[] results = {PackageManager.PERMISSION_DENIED, PackageManager.PERMISSION_GRANTED};
        assertTrue(AddReportActivity.hasGrantedPermission(results));
    }

    @Test
    public void hasGrantedPermission_returnsFalseWhenAllDeniedOrEmpty() {
        assertFalse(AddReportActivity.hasGrantedPermission(new int[]{
                PackageManager.PERMISSION_DENIED,
                PackageManager.PERMISSION_DENIED
        }));
        assertFalse(AddReportActivity.hasGrantedPermission(new int[]{}));
    }
}

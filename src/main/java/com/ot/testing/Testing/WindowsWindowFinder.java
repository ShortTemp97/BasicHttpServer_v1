package com.ot.testing.Testing;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.*;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.RECT;

import java.util.Locale;

public final class WindowsWindowFinder {
//
//    private WindowsWindowFinder() {}
//
//    public static long findChromeWindowHandleByTitleOrUrl(String hostname) {
//        if (hostname == null) return 0L;
//
//        final String needle = hostname.toLowerCase(Locale.ROOT);
//        final long[] found = {0L};
//
//        User32.INSTANCE.EnumWindows((hwnd, data) -> {
//
//            if (!User32.INSTANCE.IsWindowVisible(hwnd)) return true;
//
//            // Title
//            char[] titleBuffer = new char[1024];
//            User32.INSTANCE.GetWindowText(hwnd, titleBuffer, titleBuffer.length);
//            String title = Native.toString(titleBuffer).toLowerCase(Locale.ROOT);
//
//            // Class
//            char[] classBuffer = new char[256];
//            User32.INSTANCE.GetClassName(hwnd, classBuffer, classBuffer.length);
//            String className = Native.toString(classBuffer);
//
//            // Size filter
//            RECT rect = new RECT();
//            User32.INSTANCE.GetWindowRect(hwnd, rect);
//
//            int width = rect.right - rect.left;
//            int height = rect.bottom - rect.top;
//
//            if (width < 200 || height < 150) return true;
//
//            boolean isChrome = "Chrome_WidgetWin_1".equals(className);
//            boolean matches = title.contains(needle);
//
//            if (isChrome && matches) {
//                found[0] = Pointer.nativeValue(hwnd.getPointer());
//                return false;
//            }
//
//            return true;
//
//        }, null);
//
//        return found[0];
//    }
//
//    public static void forceForeground(long hwndValue) {
//        if (hwndValue == 0L) return;
//
//        HWND hwnd = new HWND(new Pointer(hwndValue));
//
//        if (User32.INSTANCE.IsIconic(hwnd)) {
//            User32.INSTANCE.ShowWindow(hwnd, WinUser.SW_RESTORE);
//        } else {
//            User32.INSTANCE.ShowWindow(hwnd, WinUser.SW_SHOW);
//        }
//
//        User32.INSTANCE.SetForegroundWindow(hwnd);
//        User32.INSTANCE.SetFocus(hwnd);
//    }
}
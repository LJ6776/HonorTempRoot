package com.aap.temproot;

import android.app.Application;

import rikka.shizuku.ShizukuProvider;

/**
 * Disable Shizuku API's automatic Sui initialization before any ContentProvider
 * is created. This app only uses the regular Shizuku binder; touching the Sui
 * bridge during provider startup could block the app before its first frame.
 */
public final class App extends Application {
    static {
        ShizukuProvider.disableAutomaticSuiInitialization();
    }
}

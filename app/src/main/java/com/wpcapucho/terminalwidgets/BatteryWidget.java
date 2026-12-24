package com.wpcapucho.terminalwidgets;

import android.appwidget.AppWidgetManager;
import android.content.Context;

public class BatteryWidget extends Widgets.Base {
    @Override void update(Context ctx, AppWidgetManager mgr, int[] ids) {
        Widgets.updateBattery(ctx, mgr, ids);
    }
}

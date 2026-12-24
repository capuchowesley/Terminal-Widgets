package com.wpcapucho.terminalwidgets;

import android.appwidget.AppWidgetManager;
import android.content.Context;

public class ClockWidget extends Widgets.Base {
    @Override void update(Context ctx, AppWidgetManager mgr, int[] ids) {
        Widgets.updateClock(ctx, mgr, ids);
    }
}

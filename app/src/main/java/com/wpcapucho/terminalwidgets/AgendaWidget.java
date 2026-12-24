package com.wpcapucho.terminalwidgets;

import android.appwidget.AppWidgetManager;
import android.content.Context;

public class AgendaWidget extends Widgets.Base {
    @Override void update(Context ctx, AppWidgetManager mgr, int[] ids) {
        Widgets.updateAgenda(ctx, mgr, ids);
    }
}

package com.sonyericsson.timescape.ui.adapter.utilities;

/* loaded from: classes.dex */
public interface SourceChangedListener {

    public static class PrepareSourceCursorChangeInfo {
        public long firstEventCreatedTime;
        public long lastEventCreatedTime;
        public int numberOfEvents;
        public String sourceId;
    }

    void onPrepareSourceCursorChange(PrepareSourceCursorChangeInfo prepareSourceCursorChangeInfo);

    void onSourceCursorChanged(int i);
}

package com.sonyericsson.timescape.ui.adapter.utilities;

import android.app.Activity;
import android.database.Cursor;
import android.os.AsyncTask;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.splinelist.SplineListNode;
import com.sonyericsson.timescape.splinelist.behavior.ListBehaviourCommon;
import com.sonyericsson.timescape.ui.FacetsHandler;
import com.sonyericsson.timescape.ui.adapter.FacetsSourcesAdapter;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceCache;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceChangedListener;
import com.sonyericsson.timescape.ui.splineview.SplineView;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class EventStreamSourceManager implements SourceChangedListener {
    private static final int AMOUNT_OF_STATIC_SERVICES = 1;
    private static final int INVALID_POSITION = -1;
    EventStreamManagerListener mEventStreamManagerListener;
    private FacetsHandler mFacetsHandler;
    private String mLastServiceId;
    private SourceChangePostJob mNextCursorChangeCompleteJob;
    private Activity mResponsibleActivity;
    private SplineListCursorAdapter mSplineListAdapter;
    private SplineView mSplineView;
    private ArrayList<Integer> mSourceList = new ArrayList<>();
    private int mSourceChangeJobIdCounter = 0;
    private int mEventCount = 0;
    private long mNewestCreatedTime = -1;
    private long mOldestCreatedTime = -1;
    private String mSourceIdOfEvents = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;

    public interface EventStreamManagerListener {
        void onPrepareSourceChange(SourceChangedListener.PrepareSourceCursorChangeInfo prepareSourceCursorChangeInfo);
    }

    public static class SourceChangePostJob {
        int mCursorChangeId;
        Runnable mJob;

        public SourceChangePostJob(int cursorChangeId, Runnable job) {
            this.mCursorChangeId = cursorChangeId;
            this.mJob = job;
        }
    }

    public EventStreamSourceManager(FacetsHandler facetsHandler, SplineView splineView, Activity responsibleActivity, String lastKnownServiceId) {
        this.mLastServiceId = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;
        this.mFacetsHandler = facetsHandler;
        this.mSplineView = splineView;
        this.mResponsibleActivity = responsibleActivity;
        if (lastKnownServiceId != null) {
            this.mLastServiceId = lastKnownServiceId;
        }
        this.mSplineListAdapter = this.mSplineView.getSplineListAdapter();
        this.mSplineListAdapter.addSourceListener(this);
    }

    public void processChangeSourceEvent() {
        boolean isRequested = ChangeSourceMonitor.isRequested();
        if (isRequested) {
            ChangeSourceEvent event = ChangeSourceMonitor.getEvent();
            if (event.eventType == 2) {
                processSplineSwipe(event);
            } else if (event.eventType == 1) {
                processFacetsSwipe(event);
            } else if (event.eventType == 3) {
                processKeyboardSwipe(event);
            }
            ChangeSourceMonitor.reset();
        }
    }

    private void processFacetsSwipe(ChangeSourceEvent swipe) {
        int currentPos = getPositionBySourceId(this.mSplineListAdapter.getCurrentSourceId());
        if (swipe.position != currentPos) {
            Runnable swipeJob = createActionFromChangeSourceEvent();
            String serviceId = getSourceIdByPosition(swipe.position);
            updateEventStreamAdapterCursorByServiceId(serviceId, swipeJob);
        }
    }

    private void processSplineSwipe(ChangeSourceEvent changeSourceEvent) {
        String newServiceId;
        if (changeSourceEvent.xVelocity < 0.0f) {
            newServiceId = getServiceIdByDirection(1);
        } else {
            newServiceId = getServiceIdByDirection(2);
        }
        Runnable swipeJob = createActionFromChangeSourceEvent();
        updateEventStreamAdapterCursorByServiceId(newServiceId, swipeJob);
    }

    private void processKeyboardSwipe(ChangeSourceEvent changeSourceEvent) {
        String newSourceId = getServiceIdByDirection(changeSourceEvent.direction);
        Runnable swipeJob = createActionFromChangeSourceEvent();
        updateEventStreamAdapterCursorByServiceId(newSourceId, swipeJob);
    }

    private Runnable createActionFromChangeSourceEvent() {
        return new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.utilities.EventStreamSourceManager.1
            @Override // java.lang.Runnable
            public void run() {
                SplineListNode splineListNode = EventStreamSourceManager.this.mSplineView.getSplineListNode();
                ChangeSourceEvent changeSourceEvent = ChangeSourceMonitor.getEvent();
                if (splineListNode != null) {
                    if (changeSourceEvent.eventType == 2) {
                        if (!splineListNode.motionSwipe(changeSourceEvent.xVelocity, changeSourceEvent.yVelocity, changeSourceEvent.distance, changeSourceEvent.yPos)) {
                            splineListNode.snap();
                        }
                    } else if (changeSourceEvent.eventType == 1) {
                        splineListNode.swipeWithDirection(changeSourceEvent.direction, false);
                    } else if (changeSourceEvent.eventType == 3) {
                        splineListNode.swipeWithDirection(changeSourceEvent.direction, true);
                    }
                }
            }
        };
    }

    @Override // com.sonyericsson.timescape.ui.adapter.utilities.SourceChangedListener
    public void onPrepareSourceCursorChange(final SourceChangedListener.PrepareSourceCursorChangeInfo sourceInfo) {
        if (this.mEventStreamManagerListener != null) {
            this.mSplineView.queueEvent(new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.utilities.EventStreamSourceManager.2
                @Override // java.lang.Runnable
                public void run() {
                    if (EventStreamSourceManager.this.mEventStreamManagerListener != null) {
                        EventStreamSourceManager.this.mEventStreamManagerListener.onPrepareSourceChange(sourceInfo);
                    }
                }
            });
        }
    }

    public void setEventStreamManagerListener(EventStreamManagerListener listener) {
        this.mEventStreamManagerListener = listener;
    }

    @Override // com.sonyericsson.timescape.ui.adapter.utilities.SourceChangedListener
    public void onSourceCursorChanged(int changeId) {
        final String currentServiceId = this.mSplineListAdapter.getCurrentSourceId();
        if (currentServiceId != null && !currentServiceId.equals(this.mLastServiceId)) {
            this.mLastServiceId = currentServiceId;
            this.mSplineView.queueEvent(new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.utilities.EventStreamSourceManager.3
                @Override // java.lang.Runnable
                public void run() {
                    SplineListNode spline;
                    ListBehaviourCommon behavior;
                    if (EventStreamSourceManager.this.mSplineView != null && (spline = EventStreamSourceManager.this.mSplineView.getSplineListNode()) != null && (behavior = (ListBehaviourCommon) spline.getBehaviour()) != null) {
                        behavior.switchToOverviewMode(true);
                    }
                }
            });
        }
        if (this.mNextCursorChangeCompleteJob != null && this.mNextCursorChangeCompleteJob.mCursorChangeId == changeId) {
            Runnable runnable = this.mNextCursorChangeCompleteJob.mJob;
            onSourceCursorChanged(runnable);
            this.mNextCursorChangeCompleteJob = null;
        }
        this.mSplineView.runUIJob(new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.utilities.EventStreamSourceManager.4
            @Override // java.lang.Runnable
            public void run() {
                if (EventStreamSourceManager.this.mFacetsHandler != null) {
                    int facetsPos = EventStreamSourceManager.this.getPositionBySourceId(currentServiceId);
                    EventStreamSourceManager.this.mFacetsHandler.onSourceChanged(facetsPos);
                }
            }
        });
    }

    private void onSourceCursorChanged(Runnable runnable) {
        if (this.mSplineView != null) {
            this.mSplineView.queueEvent(runnable);
        }
    }

    private String getServiceIdByDirection(int direction) {
        int position;
        int position2 = getPositionBySourceId(this.mSplineListAdapter.getCurrentSourceId());
        if (direction == 1) {
            position2++;
        } else if (direction == 2) {
            position2--;
        }
        int serviceCount = getServiceCount();
        if (serviceCount > 0) {
            position = (position2 + serviceCount) % serviceCount;
        } else {
            position = 0;
        }
        return getSourceIdByPosition(position);
    }

    public void updateEventStreamAdapterCursorByServiceId(String serviceId, Runnable cursorSetJob) {
        if (cursorSetJob != null) {
            this.mNextCursorChangeCompleteJob = new SourceChangePostJob(this.mSourceChangeJobIdCounter, cursorSetJob);
        }
        this.mSplineView.getSplineListAdapter().updateCursor(serviceId, this.mSourceChangeJobIdCounter);
        this.mSourceChangeJobIdCounter++;
    }

    public void addChangeSourceEvent(ChangeSourceEvent event) {
        if (!ChangeSourceMonitor.isRequested()) {
            ChangeSourceMonitor.setEvent(event);
        }
    }

    private static class ChangeSourceMonitor {
        private static boolean isRequested = false;
        private static ChangeSourceEvent mChangeSourceEvent;

        private ChangeSourceMonitor() {
        }

        static synchronized boolean isRequested() {
            return isRequested;
        }

        static synchronized void setEvent(ChangeSourceEvent event) {
            mChangeSourceEvent = event;
            isRequested = true;
        }

        static synchronized void reset() {
            isRequested = false;
        }

        static synchronized ChangeSourceEvent getEvent() {
            return mChangeSourceEvent;
        }
    }

    public void requestRequery(Runnable runnable) {
        updateEventStreamAdapterCursorByServiceId(getCurrentServiceId(), runnable);
    }

    public String getCurrentServiceId() {
        return this.mSplineListAdapter.getCurrentSourceId();
    }

    public int getServiceCount() {
        return this.mSourceList.size() + 1;
    }

    public String getSourceIdByPosition(int pos) {
        int sourceEntryPos = pos - 1;
        if (sourceEntryPos < 0 || sourceEntryPos >= this.mSourceList.size()) {
            return SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;
        }
        String result = Integer.toString(this.mSourceList.get(sourceEntryPos).intValue());
        return result;
    }

    public int getPositionBySourceId(String sourceId) {
        if (sourceId == null || sourceId.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
            return 0;
        }
        for (int i = 0; i < this.mSourceList.size(); i++) {
            String source = Integer.toString(this.mSourceList.get(i).intValue());
            if (sourceId.equals(source)) {
                return i + 1;
            }
        }
        return -1;
    }

    private void updateSourceList() {
        this.mFacetsHandler.init(new FacetsSourcesAdapter(this.mResponsibleActivity));
        this.mSourceList.clear();
        SourceCache sourceCache = SourceCache.getInstance();
        List<SourceCache.Source> sources = sourceCache.getSources();
        for (int i = 0; i < sources.size(); i++) {
            SourceCache.Source source = sources.get(i);
            if (source.enabled) {
                this.mSourceList.add(Integer.valueOf(source.id));
            }
        }
    }

    public boolean updateSources(String sourceId) {
        Runnable cursorChangeCompleteJob = null;
        updateSourceList();
        String serviceIdToSet = sourceId;
        if (serviceIdToSet == null) {
            serviceIdToSet = this.mSplineListAdapter.getCurrentSourceId();
        }
        boolean sourceIdStillValid = false;
        for (int i = 0; i < this.mSourceList.size() && !sourceIdStillValid; i++) {
            if (Integer.toString(this.mSourceList.get(i).intValue()).equals(serviceIdToSet)) {
                sourceIdStillValid = true;
            }
        }
        if (!sourceIdStillValid) {
            serviceIdToSet = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;
        }
        int position = getPositionBySourceId(serviceIdToSet);
        if (position != -1) {
            this.mFacetsHandler.selectInNavigationArea(position);
        }
        if (serviceIdToSet.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID) || sourceId != null) {
            cursorChangeCompleteJob = new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.utilities.EventStreamSourceManager.5
                @Override // java.lang.Runnable
                public void run() throws IllegalArgumentException {
                    SplineListNode node;
                    if (EventStreamSourceManager.this.mSplineView != null && (node = EventStreamSourceManager.this.mSplineView.getSplineListNode()) != null) {
                        node.invalidateViews(false);
                    }
                }
            };
        }
        if (position == -1) {
            updateEventStreamAdapterCursorByServiceId(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID, cursorChangeCompleteJob);
            return true;
        }
        updateEventStreamAdapterCursorByServiceId(serviceIdToSet, cursorChangeCompleteJob);
        return false;
    }

    public synchronized void updateEvents() {
        getNewEventValuesIfNeeded();
        SplineListNode listNode = this.mSplineView.getSplineListNode();
        if (listNode != null && this.mResponsibleActivity != null && this.mSplineListAdapter != null) {
            new AsyncUpdateEventsTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
        }
    }

    private class AsyncUpdateEventsTask extends AsyncTask<Void, Void, Cursor> {
        int eventCountAfterNotification;
        long newestCreatedTimeAfterNotification;
        long oldestCreatedTimeAfterNotification;

        private AsyncUpdateEventsTask() {
            this.eventCountAfterNotification = 0;
            this.oldestCreatedTimeAfterNotification = 0L;
            this.newestCreatedTimeAfterNotification = 0L;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Cursor doInBackground(Void... args) {
            Cursor cursor = DBUtilities.getInstance().querySplineEventCursor(EventStreamSourceManager.this.mResponsibleActivity, EventStreamSourceManager.this.mSplineListAdapter.getCurrentSourceId());
            return cursor;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Cursor cursor) {
            super.onPostExecute((AsyncUpdateEventsTask) cursor);
            if (cursor != null) {
                try {
                    if (cursor.moveToFirst()) {
                        this.eventCountAfterNotification = cursor.getCount();
                        if (this.eventCountAfterNotification != 0 && cursor.moveToFirst()) {
                            int index = cursor.getColumnIndex(EventStreamContentProvider.EventDataColumns.PUBLISHED_TIME);
                            this.newestCreatedTimeAfterNotification = cursor.getLong(index);
                            cursor.moveToLast();
                            this.oldestCreatedTimeAfterNotification = cursor.getLong(index);
                        }
                    }
                } finally {
                    if (cursor != null) {
                        cursor.close();
                    }
                }
            }
            SplineListNode listNode = EventStreamSourceManager.this.mSplineView.getSplineListNode();
            if (this.newestCreatedTimeAfterNotification > EventStreamSourceManager.this.mNewestCreatedTime) {
                listNode.onNewEvent(this.eventCountAfterNotification - EventStreamSourceManager.this.mEventCount);
            } else if (this.eventCountAfterNotification < EventStreamSourceManager.this.mEventCount) {
                listNode.onDeleteEvent(EventStreamSourceManager.this.mEventCount - this.eventCountAfterNotification);
            } else if (EventStreamSourceManager.this.mEventCount == this.eventCountAfterNotification && this.oldestCreatedTimeAfterNotification < EventStreamSourceManager.this.mOldestCreatedTime) {
                listNode.onDeleteEvent(EventStreamSourceManager.this.mEventCount - this.eventCountAfterNotification);
            } else {
                listNode.onUpdateEvent();
            }
            EventStreamSourceManager.this.mNewestCreatedTime = this.newestCreatedTimeAfterNotification;
            EventStreamSourceManager.this.mOldestCreatedTime = this.oldestCreatedTimeAfterNotification;
            EventStreamSourceManager.this.mEventCount = this.eventCountAfterNotification;
        }
    }

    private void getNewEventValuesIfNeeded() {
        String currentSourceId = this.mSplineView.getSplineListAdapter().getCurrentSourceId();
        if (!currentSourceId.equals(this.mSourceIdOfEvents)) {
            this.mSourceIdOfEvents = currentSourceId;
            this.mEventCount = this.mSplineView.getSplineListAdapter().getTileCount();
            this.mOldestCreatedTime = this.mSplineView.getSplineListAdapter().getLastTileCreatedTime();
            this.mNewestCreatedTime = this.mSplineView.getSplineListAdapter().getFirstTileCreatedTime();
        }
    }
}

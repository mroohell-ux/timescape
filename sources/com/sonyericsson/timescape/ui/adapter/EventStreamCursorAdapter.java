package com.sonyericsson.timescape.ui.adapter;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.SQLException;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.net.Uri;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FilterQueryProvider;
import android.widget.ImageView;
import android.widget.TextView;
import com.sonyericsson.timescape.TimeFormatter;
import com.sonyericsson.timescape.splinelist.SplineListCursorAdapter;
import com.sonyericsson.timescape.splinelist.SplineListItemBehaviour;
import com.sonyericsson.timescape.splinelist.SplineListItemNode;
import com.sonyericsson.timescape.ui.R;
import com.sonyericsson.timescape.ui.SplineActivity;
import com.sonyericsson.timescape.ui.TimescapeApplication;
import com.sonyericsson.timescape.ui.adapter.utilities.ContactsDBUtilities;
import com.sonyericsson.timescape.ui.adapter.utilities.DBUtilities;
import com.sonyericsson.timescape.ui.adapter.utilities.EventStreamContentProvider;
import com.sonyericsson.timescape.ui.adapter.utilities.IconHandler;
import com.sonyericsson.timescape.ui.adapter.utilities.ImageDecoder;
import com.sonyericsson.timescape.ui.adapter.utilities.PluginCache;
import com.sonyericsson.timescape.ui.adapter.utilities.SourceChangedListener;
import com.sonyericsson.timescape.ui.texture.TextureHandler;
import com.sonyericsson.ui3d.core.adt.WorkTask;
import com.sonyericsson.ui3d.core.adt.WorkingQueue;
import com.sonyericsson.ui3d.core.math.MathExt;
import com.sonyericsson.ui3d.core.node.Node;
import com.sonyericsson.ui3d.core.texture.Texture;
import com.sonyericsson.ui3d.core.util.UI3DUtil;
import java.io.IOException;

/* loaded from: classes.dex */
public class EventStreamCursorAdapter extends SplineListCursorAdapter implements FilterQueryProvider {
    static final float BASELINE_FONT_SCALE_VALUE = 1.0f;
    private static final boolean DEBUG_RUN_WITHOUT_EVENT_STREAM = false;
    private static final boolean DEBUG_TEXTURE_CACHE_DISABLED = false;
    private static final String TAG = "EventStreamCursorAdapter";
    private WorkingQueue mBgTextureWorkQueue;
    private boolean mCancelOngoingQueriesWhenFinished;
    private Canvas mContentTextureCanvas;
    private ContentTileViewHolder mContentTileViewHolder;
    private View mContentView;
    private int mContentViewMeasuredHeight;
    private int mContentViewMeasuredWidth;
    private int mContentViewNonExpandedMeasuredHeight;
    private WorkingQueue mContentWorkQueue;
    private Context mContext;
    private String mCurrentSourceId;
    private WorkingQueue mCursorChangeWorkQueue;
    private long mFirstTileCreatedTime;
    private ImageDecoder mImageDecoder;
    private boolean mIsEmptySpline;
    private long mLastTileCreatedTime;
    private SourceChangedListener mSourceChangedListener;
    private TextureHandler mTextureHandler;
    private int mTileCount;
    private int mTileLayoutMinSpaceBetweenDateAndText;
    private Rect mTileRect;
    private static Paint mPaint = new Paint();
    private static final ContentTextureInfo DEFAULT_CONTENT_TEXTURE_INFO = new ContentTextureInfo();

    public static class TileData {
        public String FriendKey = null;
        public String EventKey = null;
        public long Timestamp = 0;
        public String Title = null;
        public String DisplayName = null;
        public String Message = null;
        public String IconImageUri = null;
        public String AdditionalServiceIcon = null;
        public String BackgroundImageUri = null;
        public long SourceId = -1;
    }

    private static class ContentTileViewHolder {
        private ImageView mAdditionalServiceIcon;
        private TextView mDate;
        private TextView mEventTitle;
        private TextView mMessage;
        private ImageView mServiceIcon;
        private TextView mTileHeader;

        private ContentTileViewHolder() {
        }
    }

    static class ContentTextureInfoWithBitmap {
        Bitmap mBitmap;
        ContentTextureInfo mContentTextureInfo = new ContentTextureInfo();

        ContentTextureInfoWithBitmap() {
        }
    }

    static abstract class WorkTaskExt extends WorkTask {
        protected final int mNodePosition;
        protected TileData mTileData;

        @Override // com.sonyericsson.ui3d.core.adt.WorkTask
        public abstract void execute();

        public WorkTaskExt(Node owner, TileData tileData, int nodePosition, long threadSafeTileDataVersion) {
            super(owner);
            this.mTileData = tileData;
            this.mNodePosition = nodePosition;
            this.mThreadSafeTileDataVersion = threadSafeTileDataVersion;
        }
    }

    public static class ContentTextureInfo {
        public float mPreviewExpandTextureCoordinateIntervalBegin;
        public float mPreviewExpandTextureCoordinateIntervalEnd;
        public float mReducedExpansionFactor;
        String mTimeStamp;

        ContentTextureInfo() {
            this.mTimeStamp = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;
            this.mReducedExpansionFactor = 0.5f;
            this.mPreviewExpandTextureCoordinateIntervalBegin = -1.0f;
            this.mPreviewExpandTextureCoordinateIntervalEnd = -1.0f;
        }

        public ContentTextureInfo(float exp, float begin, float end) {
            this.mTimeStamp = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;
            this.mReducedExpansionFactor = exp;
            this.mPreviewExpandTextureCoordinateIntervalBegin = begin;
            this.mPreviewExpandTextureCoordinateIntervalEnd = end;
        }
    }

    public EventStreamCursorAdapter(Context context, Cursor eventCursor, TextureHandler textureHandler) throws Resources.NotFoundException {
        super(context, eventCursor, false);
        this.mCurrentSourceId = SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID;
        this.mFirstTileCreatedTime = -1L;
        this.mLastTileCreatedTime = -1L;
        this.mTileCount = -1;
        this.mImageDecoder = new ImageDecoder();
        this.mCancelOngoingQueriesWhenFinished = false;
        this.mContext = context;
        this.mTextureHandler = textureHandler;
        this.mContentTextureCanvas = new Canvas();
        int tmpWidth = this.mContext.getResources().getInteger(R.integer.spline_tile_texture_width);
        this.mContentViewMeasuredWidth = tmpWidth;
        this.mContentViewMeasuredHeight = tmpWidth;
        this.mContentViewNonExpandedMeasuredHeight = this.mContentViewMeasuredHeight / 2;
        this.mTileLayoutMinSpaceBetweenDateAndText = this.mContext.getResources().getInteger(R.integer.spline_tile_space_between_date_and_text);
        this.mTileRect = new Rect(0, 0, (int) (this.mContentViewMeasuredWidth * 0.75d), (int) (this.mContentViewMeasuredHeight * 0.75d));
        setFilterQueryProvider(this);
        this.mContentWorkQueue = new WorkingQueue();
        this.mContentWorkQueue.start();
        this.mBgTextureWorkQueue = new WorkingQueue();
        this.mBgTextureWorkQueue.start();
        this.mCursorChangeWorkQueue = new WorkingQueue();
        this.mCursorChangeWorkQueue.start(10);
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public void destroy() {
        if (this.mTextureHandler != null) {
            this.mTextureHandler.destroy();
        }
        if (this.mContentWorkQueue != null) {
            this.mContentWorkQueue.destroy();
        }
        if (this.mBgTextureWorkQueue != null) {
            this.mBgTextureWorkQueue.destroy();
        }
        if (this.mCursorChangeWorkQueue != null) {
            this.mCursorChangeWorkQueue.destroy();
        }
        Runnable runnable = new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.1
            @Override // java.lang.Runnable
            public void run() {
                EventStreamCursorAdapter.this.changeCursor(null);
                EventStreamCursorAdapter.this.mCancelOngoingQueriesWhenFinished = true;
            }
        };
        ((SplineActivity) this.mContext).postToGLThread(runnable);
    }

    @Override // android.widget.CursorAdapter
    public View newView(Context context, Cursor cursor, ViewGroup viewGroup) {
        return this.mContentView;
    }

    @Override // android.widget.CursorAdapter
    public void bindView(View view, Context context, Cursor cursor) {
    }

    private boolean cursorIsValid(Cursor cursor, int position) {
        return (cursor == null || cursor.isClosed() || position >= cursor.getCount()) ? false : true;
    }

    private boolean cursorIsValid(Cursor cursor) {
        return (cursor == null || cursor.isClosed()) ? false : true;
    }

    protected Bitmap getBackgroundBitmapForPosition(TileData tileData) throws IOException {
        Bitmap backgroundImage = null;
        if (tileData.BackgroundImageUri != null && tileData.BackgroundImageUri.length() > 0) {
            Uri imageUri = Uri.parse(tileData.BackgroundImageUri);
            backgroundImage = this.mImageDecoder.decodeImageFromUri(this.mContext, imageUri, TextureHandler.TEXTURE_TYPE_NON_TRANSPARENT);
        } else if (tileData.FriendKey != null) {
            String referenceUri = getContactReferenceUri(tileData.SourceId, tileData.FriendKey);
            Uri contactUri = null;
            if (referenceUri != null && referenceUri.startsWith(ContactsContract.RawContacts.CONTENT_URI.toString())) {
                contactUri = getContactUriFromRawContactId(referenceUri);
            } else if (referenceUri != null) {
                contactUri = Uri.parse(referenceUri);
            }
            if (contactUri != null && !ContactsContract.Contacts.CONTENT_URI.equals(contactUri)) {
                ContactsDBUtilities contactDBUtilities = new ContactsDBUtilities();
                backgroundImage = this.mImageDecoder.decodeContactImageFromUri(this.mContext, contactUri, TextureHandler.TEXTURE_TYPE_NON_TRANSPARENT, contactDBUtilities);
            }
        }
        if (backgroundImage == null) {
            return null;
        }
        Bitmap fixedBitmap = fixBackgroundBitmap(backgroundImage, this.mContext);
        backgroundImage.recycle();
        return fixedBitmap;
    }

    private String getBackgroundUriForPosition(Cursor cursor) {
        String backgroundImageUri = cursor.getString(cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.IMAGE_URI));
        if (backgroundImageUri == null || backgroundImageUri.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
            String backgroundImageUri2 = cursor.getString(cursor.getColumnIndexOrThrow("profile_image_uri"));
            if (backgroundImageUri2 == null || backgroundImageUri2.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
                return cursor.getString(cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.POSTER_IMAGE_URI));
            }
            return backgroundImageUri2;
        }
        return backgroundImageUri;
    }

    private String getSourceID(Cursor cursor) {
        String sourceID = cursor.getString(cursor.getColumnIndexOrThrow("source_id"));
        return sourceID;
    }

    protected Bitmap getIconBitmapForPosition(TileData tileData) throws IOException {
        if (tileData.IconImageUri == null || tileData.IconImageUri.length() <= 0) {
            return null;
        }
        Uri imageUri = Uri.parse(tileData.IconImageUri);
        Bitmap iconImage = IconHandler.getIcon(this.mContext, imageUri);
        return iconImage;
    }

    private Bitmap fixBackgroundBitmap(Bitmap bitmap, Context context) {
        if (bitmap == null) {
            return null;
        }
        int originalWidth = bitmap.getWidth();
        int originalHeight = bitmap.getHeight();
        float scaleRatioWidth = this.mContentViewMeasuredWidth / originalWidth;
        float scaleRatioHeight = this.mContentViewNonExpandedMeasuredHeight / originalHeight;
        if (scaleRatioWidth >= scaleRatioHeight) {
            scaleRatioHeight = scaleRatioWidth;
        }
        float scaleRatio = scaleRatioHeight * 0.5f;
        int sourceWidth = originalWidth;
        int sourceHeight = originalHeight;
        if (scaleRatio > BASELINE_FONT_SCALE_VALUE) {
            sourceWidth = (int) (bitmap.getWidth() * scaleRatio);
            sourceHeight = (int) (bitmap.getHeight() * scaleRatio);
        }
        Rect dst = MathExt.scaleToMinimumAndKeepAspectRatio(new Rect(0, 0, sourceWidth, sourceHeight), this.mTileRect);
        Rect src = new Rect(0, 0, dst.width(), dst.height());
        dst.offset(this.mContentViewMeasuredWidth - dst.width(), 0);
        Bitmap temp = null;
        try {
            if (originalWidth == src.width() && originalHeight == src.height()) {
                temp = bitmap;
            } else {
                temp = Bitmap.createScaledBitmap(bitmap, src.width(), src.height(), true);
            }
        } catch (OutOfMemoryError e) {
            Log.e(TimescapeApplication.Config.LOG_TAG, "Failed to create temp bitmap", e);
        }
        if (temp == null) {
            return null;
        }
        Bitmap destBitmap = null;
        try {
            destBitmap = Bitmap.createBitmap(this.mContentViewMeasuredWidth, this.mContentViewMeasuredHeight, TextureHandler.TEXTURE_TYPE_NON_TRANSPARENT);
        } catch (OutOfMemoryError e2) {
            Log.e(TimescapeApplication.Config.LOG_TAG, "Failed to create destBitmap", e2);
        }
        if (destBitmap == null) {
            return null;
        }
        Canvas canvas = new Canvas(destBitmap);
        canvas.drawBitmap(temp, src, dst, mPaint);
        temp.recycle();
        return destBitmap;
    }

    private void initContentViewsIfNeeded() {
        if (this.mContentView == null) {
            this.mContentView = View.inflate(this.mContext, R.layout.tile_selected, null);
            this.mContentTileViewHolder = new ContentTileViewHolder();
            this.mContentTileViewHolder.mTileHeader = (TextView) this.mContentView.findViewById(R.id.tile_header);
            this.mContentTileViewHolder.mEventTitle = (TextView) this.mContentView.findViewById(R.id.event_title);
            this.mContentTileViewHolder.mMessage = (TextView) this.mContentView.findViewById(R.id.tile_message);
            this.mContentTileViewHolder.mDate = (TextView) this.mContentView.findViewById(R.id.tile_date);
            this.mContentTileViewHolder.mServiceIcon = (ImageView) this.mContentView.findViewById(R.id.service_icon);
            this.mContentTileViewHolder.mAdditionalServiceIcon = (ImageView) this.mContentView.findViewById(R.id.additional_service_icon);
        }
    }

    int getMaximumNbrOfTextLines(TileData tileData, int resourcesMaxLines, float currentFontScale) {
        if (tileData == null || tileData.Title == null || tileData.Title.length() == 0 || tileData.DisplayName == null || tileData.DisplayName.length() == 0) {
            if (currentFontScale > BASELINE_FONT_SCALE_VALUE) {
                int numberOfTextLines = resourcesMaxLines - 1;
                return numberOfTextLines;
            }
            return resourcesMaxLines;
        }
        if (currentFontScale > BASELINE_FONT_SCALE_VALUE) {
            int numberOfTextLines2 = resourcesMaxLines - 2;
            return numberOfTextLines2;
        }
        int numberOfTextLines3 = resourcesMaxLines - 1;
        return numberOfTextLines3;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ContentTextureInfoWithBitmap getForegroundBitmapForPosition(SplineListItemBehaviour affectedNodeBehaviour, TileData tileData, Bitmap targetBitmap) throws Resources.NotFoundException, IOException {
        initContentViewsIfNeeded();
        this.mContentTextureCanvas.setBitmap(targetBitmap);
        targetBitmap.eraseColor(0);
        int resourcesMaxLines = this.mContext.getResources().getInteger(R.integer.tile_message_field_max_lines);
        float currentFontScale = this.mContext.getResources().getConfiguration().fontScale;
        int maxMessageLines = getMaximumNbrOfTextLines(tileData, resourcesMaxLines, currentFontScale);
        if (tileData.DisplayName == null || tileData.DisplayName.length() == 0) {
            this.mContentTileViewHolder.mTileHeader.setText(tileData.Title);
            this.mContentTileViewHolder.mEventTitle.setVisibility(8);
        } else {
            this.mContentTileViewHolder.mTileHeader.setText(tileData.DisplayName);
            if (tileData.Title == null || tileData.Title.length() == 0) {
                this.mContentTileViewHolder.mEventTitle.setVisibility(8);
            } else {
                this.mContentTileViewHolder.mEventTitle.setText(tileData.Title);
                this.mContentTileViewHolder.mEventTitle.setVisibility(0);
            }
        }
        this.mContentTileViewHolder.mMessage.setMaxLines(maxMessageLines);
        String formattedTime = TimeFormatter.toRelativeTimeText(this.mContext, System.currentTimeMillis(), tileData.Timestamp);
        this.mContentTileViewHolder.mDate.setText(formattedTime);
        this.mContentTileViewHolder.mMessage.setText(tileData.Message);
        Bitmap iconBitmap = getIconBitmapForPosition(tileData);
        if (iconBitmap == null) {
            iconBitmap = IconHandler.getDefaultIcon(this.mContext);
        }
        if (iconBitmap != null) {
            this.mContentTileViewHolder.mServiceIcon.setImageBitmap(iconBitmap);
        }
        if (tileData.AdditionalServiceIcon == null) {
            this.mContentTileViewHolder.mAdditionalServiceIcon.setImageBitmap(null);
            this.mContentTileViewHolder.mAdditionalServiceIcon.setVisibility(8);
        } else {
            Bitmap additionalServiceIconBitmap = IconHandler.getIcon(this.mContext, Uri.parse(tileData.AdditionalServiceIcon));
            if (additionalServiceIconBitmap != null) {
                this.mContentTileViewHolder.mAdditionalServiceIcon.setImageBitmap(additionalServiceIconBitmap);
                this.mContentTileViewHolder.mAdditionalServiceIcon.setVisibility(0);
            }
        }
        ContentTextureInfoWithBitmap contentData = new ContentTextureInfoWithBitmap();
        int width = View.MeasureSpec.makeMeasureSpec(this.mContentViewMeasuredWidth, 1073741824);
        int height = View.MeasureSpec.makeMeasureSpec(this.mContentViewMeasuredHeight, 1073741824);
        this.mContentView.measure(width, height);
        this.mContentView.layout(0, 0, this.mContentViewMeasuredWidth, this.mContentViewMeasuredHeight);
        int tileMessageBottomPos = this.mContentTileViewHolder.mMessage.getBottom();
        int tileDateTopPos = this.mContentTileViewHolder.mDate.getTop();
        int freeSpace = tileDateTopPos - tileMessageBottomPos;
        int reducedHeight = freeSpace - this.mTileLayoutMinSpaceBetweenDateAndText;
        int adjustedHeight = this.mContentViewMeasuredHeight - reducedHeight;
        if (reducedHeight > 0) {
            if (adjustedHeight < this.mContentViewMeasuredHeight / 2) {
                adjustedHeight = this.mContentViewMeasuredHeight / 2;
            }
            int width2 = View.MeasureSpec.makeMeasureSpec(this.mContentViewMeasuredWidth, 1073741824);
            int height2 = View.MeasureSpec.makeMeasureSpec(adjustedHeight, 1073741824);
            this.mContentView.measure(width2, height2);
            this.mContentView.layout(0, 0, this.mContentViewMeasuredWidth, adjustedHeight);
        }
        contentData.mContentTextureInfo.mReducedExpansionFactor = adjustedHeight / this.mContentViewMeasuredHeight;
        int tileMessageTopPos = (this.mContentTileViewHolder.mEventTitle == null || this.mContentTileViewHolder.mEventTitle.getVisibility() != 0) ? this.mContentTileViewHolder.mMessage.getTop() : this.mContentTileViewHolder.mEventTitle.getTop();
        int tileDateTopPos2 = this.mContentTileViewHolder.mDate.getTop();
        Rect bounds = new Rect();
        this.mContentTileViewHolder.mMessage.getLineBounds(0, bounds);
        int topLineHeight = bounds.height() + 1;
        contentData.mContentTextureInfo.mPreviewExpandTextureCoordinateIntervalBegin = (tileMessageTopPos + topLineHeight) / this.mContentViewMeasuredHeight;
        Rect bounds2 = new Rect();
        int lastLine = this.mContentTileViewHolder.mMessage.getLineCount();
        this.mContentTileViewHolder.mMessage.getLineBounds(lastLine - 1, bounds2);
        int extraCharacterHeightBelowBottom = bounds2.height() - this.mContentTileViewHolder.mMessage.getLineHeight();
        int expansionLayoutBottomPos = (tileDateTopPos2 - this.mTileLayoutMinSpaceBetweenDateAndText) + extraCharacterHeightBelowBottom;
        if (expansionLayoutBottomPos < this.mContentTileViewHolder.mMessage.getBottom()) {
            expansionLayoutBottomPos = this.mContentTileViewHolder.mMessage.getBottom();
        }
        contentData.mContentTextureInfo.mPreviewExpandTextureCoordinateIntervalEnd = expansionLayoutBottomPos / this.mContentViewMeasuredHeight;
        int count = this.mContentTileViewHolder.mMessage.getLineCount();
        if (count > maxMessageLines && this.mContentTileViewHolder.mMessage.getLayout() != null) {
            int lineEnd = this.mContentTileViewHolder.mMessage.getLayout().getLineEnd(maxMessageLines - 1);
            this.mContentTileViewHolder.mMessage.setText(tileData.Message.substring(0, lineEnd - 4) + this.mContext.getResources().getString(R.string.tile_truncated_text_end));
        }
        this.mContentView.draw(this.mContentTextureCanvas);
        contentData.mBitmap = targetBitmap;
        contentData.mContentTextureInfo.mTimeStamp = formattedTime;
        return contentData;
    }

    private Texture getPreviewOverlayTexture() {
        Texture previewOverlayTexture = this.mTextureHandler.getPreviewOverlayTexture();
        if (previewOverlayTexture == null) {
            View contentViewPreviewOverlay = View.inflate(this.mContext, R.layout.tile_selected_overlay, null);
            Bitmap tmpBitmap = Bitmap.createBitmap(this.mContentViewMeasuredWidth, this.mContentViewMeasuredHeight, TextureHandler.TEXTURE_TYPE_TRANSPARENT);
            tmpBitmap.eraseColor(0);
            Canvas tmpCanvas = new Canvas(tmpBitmap);
            int width = View.MeasureSpec.makeMeasureSpec(this.mContentViewMeasuredWidth, 1073741824);
            int height = View.MeasureSpec.makeMeasureSpec(this.mContentViewMeasuredHeight, 1073741824);
            contentViewPreviewOverlay.measure(width, height);
            contentViewPreviewOverlay.layout(0, 0, this.mContentViewMeasuredWidth, this.mContentViewMeasuredHeight);
            contentViewPreviewOverlay.draw(tmpCanvas);
            return this.mTextureHandler.getNewPreviewOverlayTexture(tmpBitmap);
        }
        return previewOverlayTexture;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public int getIndexForEvent(long eventHashId, Cursor cursor) {
        if (cursorIsValid(cursor)) {
            int currentPos = cursor.getPosition();
            if (cursor.moveToFirst()) {
                while (getEventHashId(cursor) != eventHashId) {
                    if (!cursor.moveToNext()) {
                    }
                }
                int result = cursor.getPosition();
                cursor.moveToPosition(currentPos);
                return result;
            }
        }
        return -1;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public Runnable getInfiniteViewAction(int position) throws IllegalArgumentException {
        Cursor cursor = getCursor();
        if (position < 0 || !cursorIsValid(cursor) || !cursor.moveToPosition(position)) {
            return null;
        }
        int columnIndex = cursor.getColumnIndexOrThrow("friend_key");
        String friendKey = cursor.isNull(columnIndex) ? null : cursor.getString(columnIndex);
        int columnIndex2 = cursor.getColumnIndexOrThrow("source_id");
        int sourceId = cursor.isNull(columnIndex2) ? -1 : cursor.getInt(columnIndex2);
        Runnable infiniteRunnable = createInfiniteViewAction(friendKey, sourceId);
        return infiniteRunnable;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public Runnable getActivityViewAction(int position) throws IllegalArgumentException {
        Cursor cursor = getCursor();
        if (position < 0 || !cursorIsValid(cursor) || !cursor.moveToPosition(position)) {
            return null;
        }
        int columnIndex = cursor.getColumnIndexOrThrow("friend_key");
        String friendKey = cursor.isNull(columnIndex) ? null : cursor.getString(columnIndex);
        int columnIndex2 = cursor.getColumnIndexOrThrow("source_id");
        int sourceId = cursor.isNull(columnIndex2) ? -1 : cursor.getInt(columnIndex2);
        int columnIndex3 = cursor.getColumnIndexOrThrow("event_key");
        String eventKey = cursor.isNull(columnIndex3) ? null : cursor.getString(columnIndex3);
        Runnable activityViewRunnable = createActivityViewAction(getItemId(position), friendKey, sourceId, eventKey);
        return activityViewRunnable;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public Node getNode(int position, Node node) throws IllegalArgumentException {
        SplineListItemNode tileChild = null;
        SplineListItemBehaviour behaviour = null;
        long threadSafeContentDataVersion = -1;
        int count = getCount();
        if (position == 0 && this.mIsEmptySpline) {
            return getEmptySplineNode(node);
        }
        if (position < 0) {
            return node;
        }
        if (position < count || count == -1) {
            if (node != null) {
                if (node instanceof SplineListItemNode) {
                    tileChild = (SplineListItemNode) node;
                } else {
                    return node;
                }
            }
            if (tileChild != null) {
                behaviour = (SplineListItemBehaviour) node.getBehaviour();
                behaviour.setIndex(position);
                threadSafeContentDataVersion = behaviour.increaseThreadSafeContentDataVersion();
            }
            Cursor cursor = getCursor();
            long uniqId = -1;
            try {
                if (!cursorIsValid(cursor, position)) {
                    Log.d(UI3DUtil.LOG_TAG, "EventStreamCursorAdapter - Invalid cursor, returning default content node.");
                    setDefaultTexture(tileChild, behaviour);
                    return node;
                }
                updateCreatedValuesIfNeeded(cursor, count);
                if (!cursor.moveToPosition(position)) {
                    setDefaultTexture(tileChild, behaviour);
                    return node;
                }
                if (behaviour != null) {
                    uniqId = getEventHashId(cursor);
                    behaviour.setId(uniqId);
                }
                long eventId = getItemId(position);
                String backgroundUri = getBackgroundUriForPosition(cursor);
                String sourceID = getSourceID(cursor);
                String friendKey = getFriendKey(cursor);
                if (sourceID == null || eventId == -1) {
                    if (behaviour != null && tileChild != null) {
                        setDefaultTexture(tileChild, behaviour);
                        return node;
                    }
                    return node;
                }
                boolean needsLoadBackgroundTask = false;
                boolean needsLoadContentTask = false;
                String backgroundCacheKeyUriFinal = backgroundUri == null ? getContactReferenceUri(Long.parseLong(sourceID), friendKey) : backgroundUri;
                String contentCacheKeyUriFinal = Long.toString(uniqId);
                if (behaviour != null && tileChild != null) {
                    if (tileChild.hasInvalidatedContent()) {
                        ContentTextureInfo contentTextureInfo = null;
                        Texture texture = this.mTextureHandler.getTextureForContent(contentCacheKeyUriFinal);
                        if (texture != null && (contentTextureInfo = (ContentTextureInfo) texture.getCustomData()) != null) {
                            long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.PUBLISHED_TIME));
                            String formattedTime = TimeFormatter.toRelativeTimeText(this.mContext, System.currentTimeMillis(), timestamp);
                            if (!contentTextureInfo.mTimeStamp.equals(formattedTime) || formattedTime == null) {
                                needsLoadContentTask = true;
                            }
                        }
                        if (texture != null && contentTextureInfo != null) {
                            tileChild.setContentTexture(texture, true);
                            tileChild.setContentInvalidated(false);
                            behaviour.setExpansionParameters(contentTextureInfo.mReducedExpansionFactor, contentTextureInfo.mPreviewExpandTextureCoordinateIntervalBegin, contentTextureInfo.mPreviewExpandTextureCoordinateIntervalEnd);
                            behaviour.setTimeStamp(contentTextureInfo.mTimeStamp);
                        } else {
                            tileChild.setContentTexture(this.mTextureHandler.getDefaultTextureForContent(), false);
                            behaviour.setExpansionParameters(DEFAULT_CONTENT_TEXTURE_INFO.mReducedExpansionFactor, DEFAULT_CONTENT_TEXTURE_INFO.mPreviewExpandTextureCoordinateIntervalBegin, DEFAULT_CONTENT_TEXTURE_INFO.mPreviewExpandTextureCoordinateIntervalEnd);
                            behaviour.setTimeStamp(DEFAULT_CONTENT_TEXTURE_INFO.mTimeStamp);
                            needsLoadContentTask = true;
                            tileChild.setContentInvalidated(false);
                        }
                    }
                    if (tileChild.hasInvalidatedBackground()) {
                        Texture texture2 = null;
                        if (backgroundCacheKeyUriFinal != null) {
                            texture2 = this.mTextureHandler.getTextureForBackground(backgroundCacheKeyUriFinal);
                        }
                        if (texture2 != null) {
                            tileChild.setBackgroundTexture(texture2, true);
                            tileChild.setBackgroundInvalidated(false);
                        } else {
                            tileChild.setBackgroundTexture(this.mTextureHandler.getDefaultTextureForBackground(), false);
                            if (backgroundCacheKeyUriFinal != null) {
                                needsLoadBackgroundTask = true;
                            }
                            tileChild.setBackgroundInvalidated(false);
                        }
                        Texture previewOverlayTexture = getPreviewOverlayTexture();
                        if (previewOverlayTexture != null) {
                            tileChild.setBackgroundPreviewOverlayTexture(previewOverlayTexture);
                        }
                    }
                    TileData tileData = getTileData(cursor);
                    this.mContentWorkQueue.addWork(new LoadContentTask(node, tileData, position, contentCacheKeyUriFinal, threadSafeContentDataVersion, eventId, needsLoadContentTask));
                    if (needsLoadBackgroundTask) {
                        this.mBgTextureWorkQueue.addWork(new LoadBackgroundTextureTask(node, tileData, position, backgroundCacheKeyUriFinal, threadSafeContentDataVersion));
                        return node;
                    }
                    return node;
                }
                return node;
            } catch (Exception e) {
                setDefaultTexture(tileChild, behaviour);
                return node;
            }
        }
        return node;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public boolean hasBackgroundWorkForNode(Node node) {
        return this.mContentWorkQueue.workExistsForNode(node) || this.mBgTextureWorkQueue.workExistsForNode(node);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeCursorInner(Cursor cursor) {
        super.changeCursor(cursor);
    }

    @Override // android.widget.FilterQueryProvider
    public Cursor runQuery(CharSequence sourceId) {
        if (sourceId == null || sourceId.length() == 0) {
            Cursor cursor = DBUtilities.getInstance().querySplineEventCursor(this.mContext, null);
            return cursor;
        }
        Cursor cursor2 = DBUtilities.getInstance().querySplineEventCursor(this.mContext, String.valueOf(sourceId));
        return cursor2;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public void updateCursor(final String serviceId, final int changeId) {
        WorkTask wt = new WorkTask(null) { // from class: com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.2
            @Override // com.sonyericsson.ui3d.core.adt.WorkTask
            public void execute() {
                final Cursor newCursor = EventStreamCursorAdapter.this.runQuery(serviceId);
                Runnable runnable = new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (newCursor != null) {
                            if (!EventStreamCursorAdapter.this.mCancelOngoingQueriesWhenFinished) {
                                if (EventStreamCursorAdapter.this.mSourceChangedListener != null) {
                                    SourceChangedListener.PrepareSourceCursorChangeInfo sourceInfo = new SourceChangedListener.PrepareSourceCursorChangeInfo();
                                    sourceInfo.sourceId = EventStreamCursorAdapter.this.mCurrentSourceId;
                                    sourceInfo.firstEventCreatedTime = EventStreamCursorAdapter.this.getFirstTileCreatedTime();
                                    sourceInfo.lastEventCreatedTime = EventStreamCursorAdapter.this.getLastTileCreatedTime();
                                    sourceInfo.numberOfEvents = EventStreamCursorAdapter.this.getTileCount();
                                    EventStreamCursorAdapter.this.mSourceChangedListener.onPrepareSourceCursorChange(sourceInfo);
                                }
                                EventStreamCursorAdapter.this.changeCursorInner(newCursor);
                                EventStreamCursorAdapter.this.mCurrentSourceId = serviceId;
                                EventStreamCursorAdapter.this.setCreatedValues(-1L, -1L, -1);
                                if (EventStreamCursorAdapter.this.mSourceChangedListener != null) {
                                    EventStreamCursorAdapter.this.mSourceChangedListener.onSourceCursorChanged(changeId);
                                    return;
                                }
                                return;
                            }
                            newCursor.close();
                        }
                    }
                };
                ((SplineActivity) EventStreamCursorAdapter.this.mContext).postToGLThread(runnable);
            }
        };
        this.mContentWorkQueue.abortAllWork();
        this.mBgTextureWorkQueue.abortAllWork();
        this.mCursorChangeWorkQueue.abortAllWork();
        this.mCursorChangeWorkQueue.addWork(wt);
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public String getCurrentSourceId() {
        return this.mCurrentSourceId;
    }

    protected Runnable createActivityViewAction(long eventId, String friendKey, long sourceId, String eventKey) {
        PluginCache pluginCache = PluginCache.getInstance();
        if (!pluginCache.isInitialized()) {
            return null;
        }
        final Intent intent = new Intent(EventStreamContentProvider.OutgoingIntents.VIEW_EVENT_INTENT);
        intent.addFlags(32);
        intent.putExtra("friend_key", friendKey);
        intent.putExtra("event_key", eventKey);
        intent.putExtra("source_id", sourceId);
        intent.putExtra(EventStreamContentProvider.IntentData.EXTRA_EVENT_ID, eventId);
        PluginCache.Plugin plugin = pluginCache.getPluginFromSource(sourceId);
        if (plugin != null) {
            String pluginKey = plugin.pluginKey;
            String packageName = plugin.packageName;
            intent.setPackage(packageName);
            if (pluginKey != null && !pluginKey.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
                intent.putExtra("plugin_key", pluginKey);
            }
        }
        Runnable runnable = new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.3
            @Override // java.lang.Runnable
            public void run() {
                EventStreamCursorAdapter.this.mContext.sendBroadcast(intent);
            }
        };
        return runnable;
    }

    protected Runnable createInfiniteViewAction(String friendKey, long sourceId) {
        if (friendKey == null) {
            return null;
        }
        final Intent intent = new Intent(EventStreamContentProvider.OutgoingIntents.INFINITE_VIEW_ACTION);
        intent.putExtra("friend_key", friendKey);
        intent.putExtra("source_id", sourceId);
        intent.setFlags(335544320);
        Runnable runnable = new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.4
            @Override // java.lang.Runnable
            public void run() {
                try {
                    EventStreamCursorAdapter.this.mContext.startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    Log.e(EventStreamCursorAdapter.TAG, "Infinite View Activity not found, could not be started");
                }
            }
        };
        return runnable;
    }

    private String getFriendKey(Cursor cursor) {
        try {
            String friendKey = cursor.getString(cursor.getColumnIndexOrThrow("friend_key"));
            return friendKey;
        } catch (SQLException e) {
            Log.w(TAG, "Failed to retrieve friendkey from cursor");
            return null;
        }
    }

    private String getContactReferenceUri(long sourceId, String friendKey) {
        Cursor friendCursor = null;
        String contactReferenceUri = null;
        if (friendKey == null) {
            return null;
        }
        try {
            try {
                friendCursor = DBUtilities.getInstance().queryFriendCursor(this.mContext, new String[]{"contacts_reference"}, "friend_key = ?  AND source_id = ?", new String[]{friendKey, SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID + sourceId});
                if (friendCursor != null && friendCursor.moveToFirst()) {
                    int columnIndex = friendCursor.getColumnIndexOrThrow("contacts_reference");
                    contactReferenceUri = friendCursor.getString(columnIndex);
                }
            } catch (SQLException e) {
                Log.w(TAG, "Failed to query friend");
                if (friendCursor != null) {
                    friendCursor.close();
                }
            }
            return contactReferenceUri;
        } finally {
            if (friendCursor != null) {
                friendCursor.close();
            }
        }
    }

    protected Uri getContactUriFromRawContactId(String rawContactUri) {
        Uri contactUri = null;
        if (rawContactUri != null && rawContactUri.startsWith(ContactsContract.RawContacts.CONTENT_URI.toString())) {
            Cursor cursor = null;
            try {
                Uri uri = Uri.parse(rawContactUri);
                cursor = this.mContext.getContentResolver().query(uri, null, null, null, null);
                if (cursor != null && cursor.moveToNext()) {
                    int columnIndex = cursor.getColumnIndex("contact_id");
                    long contactId = cursor.getLong(columnIndex);
                    contactUri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_URI, String.valueOf(contactId));
                }
                if (cursor != null) {
                    cursor.close();
                }
            } catch (SQLException e) {
                if (cursor != null) {
                    cursor.close();
                }
            } catch (Throwable th) {
                if (cursor != null) {
                    cursor.close();
                }
                throw th;
            }
        }
        return contactUri;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public void addSourceListener(SourceChangedListener sourceChangedListener) {
        this.mSourceChangedListener = sourceChangedListener;
    }

    private void setDefaultTexture(SplineListItemNode node, SplineListItemBehaviour behaviour) {
        if (node != null && behaviour != null) {
            node.setBackgroundTexture(this.mTextureHandler.getDefaultTextureForBackground(), false);
            node.setContentTexture(this.mTextureHandler.getDefaultTextureForContent(), false);
            behaviour.setExpansionParameters(DEFAULT_CONTENT_TEXTURE_INFO.mReducedExpansionFactor, DEFAULT_CONTENT_TEXTURE_INFO.mPreviewExpandTextureCoordinateIntervalBegin, DEFAULT_CONTENT_TEXTURE_INFO.mPreviewExpandTextureCoordinateIntervalEnd);
            behaviour.setTimeStamp(DEFAULT_CONTENT_TEXTURE_INFO.mTimeStamp);
            node.setContentInvalidated(false);
            node.setBackgroundInvalidated(false);
        }
    }

    TileData getTileData(Cursor cursor) throws IllegalArgumentException {
        TileData tileData = new TileData();
        int columnIndex = cursor.getColumnIndexOrThrow("friend_key");
        tileData.FriendKey = cursor.isNull(columnIndex) ? null : cursor.getString(columnIndex);
        int columnIndex2 = cursor.getColumnIndexOrThrow("event_key");
        tileData.EventKey = cursor.isNull(columnIndex2) ? null : cursor.getString(columnIndex2);
        int columnIndex3 = cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.PUBLISHED_TIME);
        tileData.Timestamp = cursor.isNull(columnIndex3) ? 0L : cursor.getLong(columnIndex3);
        int columnIndex4 = cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.TITLE);
        tileData.Title = cursor.isNull(columnIndex4) ? null : cursor.getString(columnIndex4);
        int columnIndex5 = cursor.getColumnIndexOrThrow("display_name");
        String displayName = cursor.isNull(columnIndex5) ? null : cursor.getString(columnIndex5);
        int columnIndex6 = cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.TO_DISPLAY_NAME);
        String toDisplayName = cursor.isNull(columnIndex6) ? null : cursor.getString(columnIndex6);
        tileData.DisplayName = concatFromAndToNames(displayName, toDisplayName);
        int columnIndex7 = cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.MESSAGE);
        tileData.Message = cursor.isNull(columnIndex7) ? null : cursor.getString(columnIndex7);
        int columnIndex8 = cursor.getColumnIndexOrThrow("icon_uri");
        tileData.IconImageUri = cursor.isNull(columnIndex8) ? null : cursor.getString(columnIndex8);
        int columnIndex9 = cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.STATUS_ICON_URI);
        tileData.AdditionalServiceIcon = cursor.isNull(columnIndex9) ? null : cursor.getString(columnIndex9);
        int columnIndex10 = cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.IMAGE_URI);
        tileData.BackgroundImageUri = cursor.isNull(columnIndex10) ? null : cursor.getString(columnIndex10);
        if (tileData.BackgroundImageUri == null || tileData.BackgroundImageUri.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
            int columnIndex11 = cursor.getColumnIndexOrThrow("profile_image_uri");
            tileData.BackgroundImageUri = cursor.isNull(columnIndex11) ? null : cursor.getString(columnIndex11);
        }
        if (tileData.BackgroundImageUri == null || tileData.BackgroundImageUri.equals(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID)) {
            int columnIndex12 = cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.POSTER_IMAGE_URI);
            tileData.BackgroundImageUri = cursor.isNull(columnIndex12) ? null : cursor.getString(columnIndex12);
        }
        int columnIndex13 = cursor.getColumnIndexOrThrow("source_id");
        tileData.SourceId = cursor.isNull(columnIndex13) ? -1L : cursor.getInt(columnIndex13);
        return tileData;
    }

    private static String concatFromAndToNames(String from, String to) {
        if (from != null && !from.isEmpty() && to != null && !to.isEmpty()) {
            return from + " > " + to;
        }
        return from;
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x0018  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private com.sonyericsson.ui3d.core.node.Node getEmptySplineNode(com.sonyericsson.ui3d.core.node.Node r11) {
        /*
            r10 = this;
            r2 = 0
            r8 = 0
            r7 = 0
            r4 = 0
            if (r11 == 0) goto Ld
            boolean r0 = r11 instanceof com.sonyericsson.timescape.splinelist.SplineListItemNode
            if (r0 == 0) goto L10
            r8 = r11
            com.sonyericsson.timescape.splinelist.SplineListItemNode r8 = (com.sonyericsson.timescape.splinelist.SplineListItemNode) r8
        Ld:
            if (r8 != 0) goto L18
        Lf:
            return r11
        L10:
            java.lang.String r0 = "Timescape Spline"
            java.lang.String r1 = "Failed to create welcome node"
            android.util.Log.e(r0, r1)
            goto Lf
        L18:
            com.sonyericsson.ui3d.core.node.Behaviour r7 = r11.getBehaviour()
            com.sonyericsson.timescape.splinelist.SplineListItemBehaviour r7 = (com.sonyericsson.timescape.splinelist.SplineListItemBehaviour) r7
            if (r7 != 0) goto L28
            java.lang.String r0 = "Timescape Spline"
            java.lang.String r1 = "Failed to create welcome node"
            android.util.Log.e(r0, r1)
            goto Lf
        L28:
            r7.setIndex(r4)
            long r5 = r7.increaseThreadSafeContentDataVersion()
            com.sonyericsson.timescape.ui.texture.TextureHandler r0 = r10.mTextureHandler
            com.sonyericsson.ui3d.core.texture.Texture r0 = r0.getDefaultTextureForBackground()
            r1 = 1
            r8.setBackgroundTexture(r0, r1)
            r8.setBackgroundInvalidated(r2)
            com.sonyericsson.timescape.ui.texture.TextureHandler r0 = r10.mTextureHandler
            com.sonyericsson.ui3d.core.texture.Texture r0 = r0.getDefaultTextureForContent()
            r8.setContentTexture(r0, r2)
            r8.setContentInvalidated(r2)
            com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter$ContentTextureInfo r0 = com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.DEFAULT_CONTENT_TEXTURE_INFO
            float r0 = r0.mReducedExpansionFactor
            com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter$ContentTextureInfo r1 = com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.DEFAULT_CONTENT_TEXTURE_INFO
            float r1 = r1.mPreviewExpandTextureCoordinateIntervalBegin
            com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter$ContentTextureInfo r2 = com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.DEFAULT_CONTENT_TEXTURE_INFO
            float r2 = r2.mPreviewExpandTextureCoordinateIntervalEnd
            r7.setExpansionParameters(r0, r1, r2)
            com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter$ContentTextureInfo r0 = com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.DEFAULT_CONTENT_TEXTURE_INFO
            java.lang.String r0 = r0.mTimeStamp
            r7.setTimeStamp(r0)
            com.sonyericsson.ui3d.core.adt.WorkingQueue r9 = r10.mContentWorkQueue
            com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter$LoadEmptySplineContentTask r0 = new com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter$LoadEmptySplineContentTask
            r3 = 0
            r1 = r10
            r2 = r11
            r0.<init>(r2, r3, r4, r5)
            r9.addWork(r0)
            goto Lf
        */
        throw new UnsupportedOperationException("Method not decompiled: com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.getEmptySplineNode(com.sonyericsson.ui3d.core.node.Node):com.sonyericsson.ui3d.core.node.Node");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public ContentTextureInfoWithBitmap getSingleNodeContentBitmap(Bitmap targetBitmap) {
        initContentViewsIfNeeded();
        this.mContentTextureCanvas.setBitmap(targetBitmap);
        targetBitmap.eraseColor(0);
        this.mContentTileViewHolder.mMessage.setText(this.mContext.getString(R.string.ts_empty_tile_txt));
        this.mContentTileViewHolder.mEventTitle.setText(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID);
        this.mContentTileViewHolder.mTileHeader.setText(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID);
        this.mContentTileViewHolder.mDate.setText(SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID);
        this.mContentTileViewHolder.mServiceIcon.setImageBitmap(null);
        this.mContentTileViewHolder.mAdditionalServiceIcon.setImageBitmap(null);
        int adjustedHeight = (int) (this.mContentViewMeasuredHeight * 0.5f);
        int width = View.MeasureSpec.makeMeasureSpec(this.mContentViewMeasuredWidth, 1073741824);
        int height = View.MeasureSpec.makeMeasureSpec(adjustedHeight, 1073741824);
        this.mContentView.measure(width, height);
        this.mContentView.layout(0, 0, this.mContentViewMeasuredWidth, this.mContentViewMeasuredHeight);
        this.mContentView.draw(this.mContentTextureCanvas);
        ContentTextureInfoWithBitmap contentData = new ContentTextureInfoWithBitmap();
        contentData.mContentTextureInfo.mReducedExpansionFactor = 0.5f;
        contentData.mContentTextureInfo.mPreviewExpandTextureCoordinateIntervalBegin = this.mContentTileViewHolder.mMessage.getBottom() / this.mContentViewMeasuredHeight;
        contentData.mContentTextureInfo.mPreviewExpandTextureCoordinateIntervalEnd = this.mContentTileViewHolder.mDate.getTop() / this.mContentViewMeasuredHeight;
        contentData.mBitmap = targetBitmap;
        return contentData;
    }

    private void updateCreatedValuesIfNeeded(Cursor cursor, int count) {
        if (getTileCount() == -1 && count > 0 && cursor.moveToFirst()) {
            long firstTileCreatedTime = cursor.getLong(cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.PUBLISHED_TIME));
            if (cursor.moveToLast()) {
                long lastTileCreatedTime = cursor.getLong(cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.PUBLISHED_TIME));
                setCreatedValues(firstTileCreatedTime, lastTileCreatedTime, count);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void setCreatedValues(long firstTileCreatedTime, long lastTileCreatedTime, int tileCount) {
        this.mFirstTileCreatedTime = firstTileCreatedTime;
        this.mLastTileCreatedTime = lastTileCreatedTime;
        this.mTileCount = tileCount;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public synchronized long getFirstTileCreatedTime() {
        return this.mFirstTileCreatedTime;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public synchronized long getLastTileCreatedTime() {
        return this.mLastTileCreatedTime;
    }

    @Override // com.sonyericsson.timescape.splinelist.SplineListCursorAdapter
    public synchronized int getTileCount() {
        return this.mTileCount;
    }

    @Override // android.widget.CursorAdapter, android.widget.Adapter
    public int getCount() {
        Cursor cursor = getCursor();
        if (cursorIsValid(cursor)) {
            int count = cursor.getCount();
            if (count == 0) {
                this.mIsEmptySpline = true;
                return 1;
            }
            this.mIsEmptySpline = false;
            return count;
        }
        return -1;
    }

    private long getEventHashId(Cursor cursor) throws IllegalArgumentException {
        if (!cursorIsValid(cursor)) {
            Log.e(TimescapeApplication.Config.LOG_TAG, "getEventHashId: invalid cursor");
            return 0L;
        }
        int index = cursor.getColumnIndexOrThrow("_id");
        StringBuilder builder = new StringBuilder().append(cursor.isNull(index) ? SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID : Long.valueOf(cursor.getLong(index)));
        int index2 = cursor.getColumnIndexOrThrow("display_name");
        builder.append(cursor.isNull(index2) ? SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID : Long.valueOf(cursor.getLong(index2)));
        int index3 = cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.MESSAGE);
        builder.append(cursor.isNull(index3) ? SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID : Long.valueOf(cursor.getLong(index3)));
        int index4 = cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.STATUS_ICON_URI);
        builder.append(cursor.isNull(index4) ? SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID : Long.valueOf(cursor.getLong(index4)));
        int index5 = cursor.getColumnIndexOrThrow("friend_key");
        builder.append(cursor.isNull(index5) ? SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID : Long.valueOf(cursor.getLong(index5)));
        int index6 = cursor.getColumnIndexOrThrow(EventStreamContentProvider.EventDataColumns.TITLE);
        builder.append(cursor.isNull(index6) ? SplineListCursorAdapter.MAIN_SPLINE_SERVICE_ID : Long.valueOf(cursor.getLong(index6)));
        String idString = builder.toString();
        if (idString == null) {
            return 0L;
        }
        long uniqId = idString.hashCode();
        return uniqId;
    }

    private class LoadBackgroundTextureTask extends WorkTaskExt {
        private final String mBackgroundCacheKeyUri;

        public LoadBackgroundTextureTask(Node owner, TileData tileData, int nodePosition, String backgroundCacheKeyUri, long threadSafeTileDataVersion) {
            super(owner, tileData, nodePosition, threadSafeTileDataVersion);
            this.mBackgroundCacheKeyUri = backgroundCacheKeyUri;
        }

        @Override // com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.WorkTaskExt, com.sonyericsson.ui3d.core.adt.WorkTask
        public void execute() throws IOException {
            final SplineListItemBehaviour behaviour;
            if (this.mOwner != null && EventStreamCursorAdapter.this.mTextureHandler != null && EventStreamCursorAdapter.this.mTextureHandler.isAlive() && (behaviour = (SplineListItemBehaviour) this.mOwner.getBehaviour()) != null && behaviour.getThreadSafeContentDataVersion() == this.mThreadSafeTileDataVersion) {
                Texture backgroundTexture = EventStreamCursorAdapter.this.mTextureHandler.getTextureForBackground(this.mBackgroundCacheKeyUri);
                if (backgroundTexture == null) {
                    Bitmap bgBitmap = EventStreamCursorAdapter.this.getBackgroundBitmapForPosition(this.mTileData);
                    backgroundTexture = bgBitmap != null ? EventStreamCursorAdapter.this.mTextureHandler.getNewTextureForBackground(this.mNodePosition, this.mBackgroundCacheKeyUri, bgBitmap) : EventStreamCursorAdapter.this.mTextureHandler.getDefaultTextureForBackground();
                }
                if (behaviour.getThreadSafeContentDataVersion() == this.mThreadSafeTileDataVersion && backgroundTexture != null) {
                    final Texture backgroundTextureFinal = backgroundTexture;
                    ((SplineActivity) EventStreamCursorAdapter.this.mContext).postToGLThread(new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.LoadBackgroundTextureTask.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (behaviour.getThreadSafeContentDataVersion() == LoadBackgroundTextureTask.this.mThreadSafeTileDataVersion) {
                                ((SplineListItemNode) LoadBackgroundTextureTask.this.mOwner).setBackgroundTexture(backgroundTextureFinal, true);
                            }
                        }
                    });
                }
            }
        }
    }

    private class LoadContentTask extends WorkTaskExt {
        private final String mContentCacheKeyUri;
        private final boolean mLoadContentTexture;

        public LoadContentTask(Node owner, TileData tileData, int nodePosition, String contentCacheKeyUri, long threadSafeTileDataVersion, long eventId, boolean loadContentTexture) {
            super(owner, tileData, nodePosition, threadSafeTileDataVersion);
            this.mContentCacheKeyUri = contentCacheKeyUri;
            this.mLoadContentTexture = loadContentTexture;
        }

        @Override // com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.WorkTaskExt, com.sonyericsson.ui3d.core.adt.WorkTask
        public void execute() {
            final SplineListItemBehaviour behaviour;
            Bitmap contentTextureBitmap;
            ContentTextureInfoWithBitmap contentBitmapEntry;
            final Texture contentTexture;
            if (this.mOwner != null && EventStreamCursorAdapter.this.mTextureHandler != null && EventStreamCursorAdapter.this.mTextureHandler.isAlive() && (behaviour = (SplineListItemBehaviour) this.mOwner.getBehaviour()) != null && behaviour.getThreadSafeContentDataVersion() == this.mThreadSafeTileDataVersion) {
                behaviour.setHasInfiniteViewAction(this.mTileData.FriendKey != null);
                if (this.mLoadContentTexture && (contentTextureBitmap = ((SplineListItemNode) this.mOwner).getContentTextureBitmap()) != null && (contentBitmapEntry = EventStreamCursorAdapter.this.getForegroundBitmapForPosition(behaviour, this.mTileData, contentTextureBitmap)) != null) {
                    Bitmap fgBitmap = contentBitmapEntry.mBitmap;
                    final ContentTextureInfo contentTextureInfo = contentBitmapEntry.mContentTextureInfo;
                    if (behaviour.getThreadSafeContentDataVersion() == this.mThreadSafeTileDataVersion && fgBitmap != null && contentTextureInfo != null && (contentTexture = EventStreamCursorAdapter.this.mTextureHandler.getNewTextureForContent(this.mNodePosition, this.mContentCacheKeyUri, fgBitmap, contentTextureInfo)) != null) {
                        ((SplineActivity) EventStreamCursorAdapter.this.mContext).postToGLThread(new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.LoadContentTask.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (behaviour.getThreadSafeContentDataVersion() == LoadContentTask.this.mThreadSafeTileDataVersion && contentTexture != null) {
                                    behaviour.setExpansionParameters(contentTextureInfo.mReducedExpansionFactor, contentTextureInfo.mPreviewExpandTextureCoordinateIntervalBegin, contentTextureInfo.mPreviewExpandTextureCoordinateIntervalEnd);
                                    behaviour.setTimeStamp(contentTextureInfo.mTimeStamp);
                                    ((SplineListItemNode) LoadContentTask.this.mOwner).setContentTexture(contentTexture, true);
                                }
                            }
                        });
                    }
                }
            }
        }
    }

    private class LoadEmptySplineContentTask extends WorkTaskExt {
        public LoadEmptySplineContentTask(Node owner, TileData tileData, int nodePosition, long threadSafeTileDataVersion) {
            super(owner, tileData, nodePosition, threadSafeTileDataVersion);
        }

        @Override // com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.WorkTaskExt, com.sonyericsson.ui3d.core.adt.WorkTask
        public void execute() {
            final SplineListItemBehaviour behaviour;
            ContentTextureInfoWithBitmap contentData;
            Bitmap fgBitmap;
            if (this.mOwner != null && EventStreamCursorAdapter.this.mTextureHandler != null && EventStreamCursorAdapter.this.mTextureHandler.isAlive() && (behaviour = (SplineListItemBehaviour) ((SplineListItemNode) this.mOwner).getBehaviour()) != null && behaviour.getThreadSafeContentDataVersion() == this.mThreadSafeTileDataVersion && (fgBitmap = (contentData = EventStreamCursorAdapter.this.getSingleNodeContentBitmap(((SplineListItemNode) this.mOwner).getContentTextureBitmap())).mBitmap) != null) {
                final Texture contentTexture = EventStreamCursorAdapter.this.mTextureHandler.getNewTextureForContent(this.mNodePosition, "empty", fgBitmap, contentData);
                final ContentTextureInfo contentTextureInfoToPost = contentData.mContentTextureInfo;
                if (EventStreamCursorAdapter.this.mContext instanceof SplineActivity) {
                    ((SplineActivity) EventStreamCursorAdapter.this.mContext).postToGLThread(new Runnable() { // from class: com.sonyericsson.timescape.ui.adapter.EventStreamCursorAdapter.LoadEmptySplineContentTask.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (behaviour.getThreadSafeContentDataVersion() == LoadEmptySplineContentTask.this.mThreadSafeTileDataVersion && contentTexture != null) {
                                ((SplineListItemNode) LoadEmptySplineContentTask.this.mOwner).setContentTexture(contentTexture, true);
                                behaviour.setExpansionParameters(contentTextureInfoToPost.mReducedExpansionFactor, contentTextureInfoToPost.mPreviewExpandTextureCoordinateIntervalBegin, contentTextureInfoToPost.mPreviewExpandTextureCoordinateIntervalEnd);
                                behaviour.setTimeStamp(contentTextureInfoToPost.mTimeStamp);
                                ((SplineListItemNode) LoadEmptySplineContentTask.this.mOwner).setContentInvalidated(false);
                            }
                        }
                    });
                }
            }
        }
    }
}

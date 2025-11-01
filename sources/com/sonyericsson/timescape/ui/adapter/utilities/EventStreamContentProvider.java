package com.sonyericsson.timescape.ui.adapter.utilities;

import android.net.Uri;

/* loaded from: classes.dex */
public interface EventStreamContentProvider {
    public static final String ID_COLUMN = "_id";

    public interface ConfigState {
        public static final int CONFIGURATION_NOT_NEEDED = 2;
        public static final int CONFIGURED = 0;
        public static final int NOT_CONFIGURED = 1;
    }

    public interface EnabledState {
        public static final int DISABLED = 0;
        public static final int ENABLED = 1;
    }

    public interface EventDataColumns {
        public static final String CONTACTS_REFERENCE = "contacts_reference";
        public static final String DISPLAY_NAME = "display_name";
        public static final String EVENT_KEY = "event_key";
        public static final String FRIEND_KEY = "friend_key";
        public static final String ICON_URI = "icon_uri";
        public static final String IMAGE_URI = "image_uri";
        public static final String IS_FRIEND = "is_friend";
        public static final String MESSAGE = "message";
        public static final String OUTGOING = "outgoing";
        public static final String PERSONAL = "personal";
        public static final String POSTER_IMAGE_URI = "poster_image_uri";
        public static final String PROFILE_IMAGE_URI = "profile_image_uri";
        public static final String PUBLISHED_TIME = "published_time";
        public static final String SOURCE_ID = "source_id";
        public static final String STATUS_ICON_URI = "status_icon_uri";
        public static final String TITLE = "title";
        public static final String TO_DISPLAY_NAME = "to_display_name";
        public static final String TO_KEY = "to_key";
        public static final String UUID = "unique_id";
        public static final String _ID = "_id";
    }

    public interface EventStreamPreferences {
        public static final String SETTING_PREFERENCE = "eventstream_settings";
        public static final String SYNC_SETTING_KEY = "sync_type";
    }

    public interface FriendColumns {
        public static final String CONTACTS_REFERENCE = "contacts_reference";
        public static final String DISPLAY_NAME = "display_name";
        public static final String FRIEND_KEY = "friend_key";
        public static final String PLUGIN_ID = "plugin_id";
        public static final String PROFILE_IMAGE_URI = "profile_image_uri";
        public static final String SOURCE_ID = "source_id";
    }

    public interface IntentData {
        public static final String EXTRA_EVENT_ID = "event_id";
        public static final String EXTRA_EVENT_KEY = "event_key";
        public static final String EXTRA_FRIEND_KEY = "friend_key";
        public static final String EXTRA_PACKAGENAME = "package_name";
        public static final String EXTRA_PLUGIN_KEY = "plugin_key";
        public static final String EXTRA_SOURCE_ID = "source_id";
        public static final String EXTRA_STATUS_UPDATE_MESSAGE = "new_status_message";
        public static final String EXTRA_SYNC_SETTING = "sync_type";
    }

    public interface OutgoingIntents {
        public static final String INFINITE_VIEW_ACTION = "com.sonyericsson.eventstream.INFINITE_VIEW_ACTION";
        public static final String REFRESH_REQUEST_INTENT = "com.sonyericsson.eventstream.REFRESH_REQUEST";
        public static final String REGISTER_PLUGINS_REQUEST_INTENT = "com.sonyericsson.eventstream.REGISTER_PLUGINS";
        public static final String SET_SETTING_INTENT = "com.sonyericsson.eventstream.SET_SETTING";
        public static final String STATUS_UPDATE_INTENT = "com.sonyericsson.eventstream.SEND_STATUS_UPDATE";
        public static final String VIEW_EVENT_INTENT = "com.sonyericsson.eventstream.VIEW_EVENT_DETAIL";
    }

    public interface PluginColumns {
        public static final String API_VERSION = "api_version";
        public static final String CONFIGURATION_ACTIVITY = "config_activity";
        public static final String CONFIGURATION_STATE = "config_state";
        public static final String CONFIGURATION_TEXT = "config_text";
        public static final String ICON_URI = "icon_uri";
        public static final String ID = "_id";
        public static final String NAME = "name";
        public static final String PACKAGE_NAME = "package";
        public static final String PLUGIN_KEY = "plugin_key";
        public static final String STATUS_SUPPORT = "status_support";
        public static final String STATUS_TEXT_MAX_LENGTH = "status_text_max_length";
        public static final String UID_NAME = "uid_name";
    }

    public interface SourceColumns {
        public static final String CURRENT_STATUS = "current_status";
        public static final String ENABLED = "enabled";
        public static final String ICON_URI = "icon_uri";
        public static final String ID = "_id";
        public static final String NAME = "name";
        public static final String PLUGIN_ID = "plugin_id";
        public static final String STATUS_TIMESTAMP = "status_timestamp";
    }

    public interface StatusSupport {
        public static final int HAS_SUPPORT_FALSE = 0;
        public static final int HAS_SUPPORT_TRUE = 1;
    }

    public interface SyncTypes {
        public static final int AUTOMATIC = 1;
        public static final int MANUAL = 0;
    }

    public interface Tables {
        public static final String EVENT_TABLE_NAME = "event";
        public static final String FRIEND_TABLE_NAME = "friend";
        public static final String PLUGIN_TABLE_NAME = "plugin";
        public static final String SOURCE_TABLE_NAME = "source";
    }

    public interface Uris {
        public static final String AUTHORITY = "com.sonyericsson.eventstream";
        public static final String AUTHORITY_IMAGES = "com.sonyericsson.eventstream.images";
        public static final String ONLINE_IMAGE_URI_QUERY_PARAM = "imageUri";
        public static final Uri BASE_URI = Uri.parse("content://com.sonyericsson.eventstream");
        public static final Uri EVENTS_CONTENT_URI = Uri.withAppendedPath(BASE_URI, "events");
        public static final Uri FRIENDS_CONTENT_URI = Uri.withAppendedPath(BASE_URI, "friends");
        public static final Uri VIEWS_PATH_URI = Uri.withAppendedPath(BASE_URI, "views");
        public static final Uri INFINITE_VIEW_URI = Uri.withAppendedPath(VIEWS_PATH_URI, "infinite");
        public static final Uri PLUGIN_URI = Uri.withAppendedPath(BASE_URI, "plugins");
        public static final Uri SOURCE_URI = Uri.withAppendedPath(BASE_URI, "sources");
        public static final String ONLINE_IMAGE_CACHE_PATH = "images";
        public static final Uri IMAGE_CACHE_URI = Uri.withAppendedPath(BASE_URI, ONLINE_IMAGE_CACHE_PATH);
        public static final Uri EVENT_DATA_CONTENT_URI = Uri.withAppendedPath(BASE_URI, "event_data");
    }
}

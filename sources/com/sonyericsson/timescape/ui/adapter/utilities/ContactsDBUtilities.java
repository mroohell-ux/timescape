package com.sonyericsson.timescape.ui.adapter.utilities;

import android.content.ContentResolver;
import android.net.Uri;
import android.provider.ContactsContract;
import java.io.InputStream;

/* loaded from: classes.dex */
public class ContactsDBUtilities {
    public InputStream getPhotoFromContacts(ContentResolver cr, Uri contactUri) {
        return ContactsContract.Contacts.openContactPhotoInputStream(cr, contactUri, true);
    }
}

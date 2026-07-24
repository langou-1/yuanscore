package com.yuanscore.common.constant;

public interface AppConstants {
    long TXT_MAX_SIZE = 1024 * 1024;
    long MIDI_MAX_SIZE = 5 * 1024 * 1024;
    long ZIP_MAX_SIZE = 50 * 1024 * 1024;
    int DEFAULT_PAGE_SIZE = 20;
    String TXT_CONTENT_TYPE = "text/plain";
    String MIDI_CONTENT_TYPE = "audio/midi";
    int MIDI_MAGIC_BYTES = 0x4D546864;
    int UPLOAD_RATE_LIMIT = 10;
}

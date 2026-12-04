package com.conferences.controller;
/**
 * Defines the notification received by observers
 * when conference information changes.
 */
public interface ConferenceObserver {
    void onConferenceChanged();
}

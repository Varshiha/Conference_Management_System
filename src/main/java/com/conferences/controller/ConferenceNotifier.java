package com.conferences.controller;
import java.util.List;
import java.util.ArrayList;

public class ConferenceNotifier {

    private static final List<ConferenceObserver> observers = new ArrayList<>();
    
    public static void addObserver(ConferenceObserver observer){
        observers.add(observer);
    }
     public static void removeObserver(ConferenceObserver observer){
        observers.remove(observer);
    }

     public static void notifyObservers(){
        for(ConferenceObserver observer : List.copyOf(observers)){
            observer.onConferenceChanged();
        }
    }
    
}

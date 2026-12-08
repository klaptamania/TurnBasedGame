package com.klapt.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.klapt.main.Main;
import com.klapt.model.Event;
import java.util.ArrayList;
import java.util.List;

public class EventManager {
    public static List<Event> allEventList = new ArrayList<>();

    @SuppressWarnings("unchecked")
    public static void loadAllEvent(String filePath){
        allEventList = Main.json.fromJson(ArrayList.class, Event.class, Gdx.files.internal(filePath));
    }

    public static void activationRandomEvent(Event.Condition type){
        //Get all event
        List<Event> currentEventType = new ArrayList<>();
        for(Event event : allEventList){
            if(event.getCondition() == type){
                currentEventType.add(event);
            }
        }

        if(currentEventType.isEmpty()) return;

        int index = MathUtils.random(0, currentEventType.size() - 1);
        Event event = currentEventType.get(index);

        if(MathUtils.randomBoolean(event.getChance())){
            active(event);
        }
    }

    private static void active(Event event){

    }
}

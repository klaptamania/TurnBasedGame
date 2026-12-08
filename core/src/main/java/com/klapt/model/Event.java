package com.klapt.model;

import lombok.Data;

@Data
public class Event {
    public enum Condition {SHOP, OUTSIDE, INSIDE, TRAINING}
    float chance;
    String name;
    Condition condition;
    String[] textureName;
}

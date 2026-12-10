package com.egggame.battle;

import java.util.ArrayList;
import java.util.List;

/**
 * Событие нанесения урона. Пассивные способности могут изменить его:
 * удвоить урон, отменить атаку, превратить её в ваншот.
 */
public class DamageEvent {

    private int amount;
    private boolean cancelled;
    private boolean instakill;
    private final List<String> notes = new ArrayList<>();

    public DamageEvent(int amount) {
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }

    public void multiply(double multiplier, String note) {
        this.amount = (int) Math.round(this.amount * multiplier);
        if (note != null) notes.add(note);
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel(String note) {
        this.cancelled = true;
        if (note != null) notes.add(note);
    }

    public boolean isInstakill() {
        return instakill;
    }

    public void instakill(String note) {
        this.instakill = true;
        if (note != null) notes.add(note);
    }

    public void addNote(String note) {
        if (note != null) notes.add(note);
    }

    public List<String> getNotes() {
        return notes;
    }

    public String notesText() {
        return notes.isEmpty() ? "" : " (" + String.join(", ", notes) + ")";
    }
}

package matchtracker.model;

import java.util.ArrayList;
import java.util.List;

import matchtracker.exceptions.MatchStateException;

// FEATURE: class
// FEATURE: encapsulation - every field is private. The counters can only go up or down by one
// through add() and remove(), and can never go below zero.
public class Team {

    private final String name;
    private final String code;
    // FEATURE: arrays - one counter per StatType, indexed by the enum's ordinal()
    private final int[] counts = new int[StatType.values().length];
    // FEATURE: List / ArrayList - shirt numbers of players who have been carded
    private final List<Integer> cautioned = new ArrayList<>();
    private final List<Integer> sentOff = new ArrayList<>();

    // FEATURE: this() - calls another constructor in the SAME class.
    // If no code is given, one is made from the first three letters of the name.
    public Team(String name) {
        this(name, defaultCode(name));
    }

    public Team(String name, String code) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A team must have a name");
        }
        // FEATURE: this. - refers to the current object's field (as opposed to the parameter)
        this.name = name.strip();
        this.code = code.strip().toUpperCase();
    }

    private static String defaultCode(String name) {
        if (name == null) {
            return "";
        }
        String letters = name.replace(" ", "");
        return letters.substring(0, Math.min(3, letters.length()));
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public void add(StatType type) {
        counts[type.ordinal()]++;
    }

    public void remove(StatType type) {
        if (counts[type.ordinal()] == 0) {
            throw new MatchStateException(name + " have no " + type.label().toLowerCase() + " to remove");
        }
        counts[type.ordinal()]--;
    }

    public int count(StatType type) {
        return counts[type.ordinal()];
    }

    // FEATURE: defensive copying - callers get a copy of the array, never the real one
    public int[] getCounts() {
        return counts.clone();
    }

    public boolean isCautioned(int shirtNumber) {
        return cautioned.contains(shirtNumber);
    }

    public boolean isSentOff(int shirtNumber) {
        return sentOff.contains(shirtNumber);
    }

    public void caution(int shirtNumber) {
        cautioned.add(shirtNumber);
    }

    public void sendOff(int shirtNumber) {
        sentOff.add(shirtNumber);
    }

    // Integer.valueOf makes sure remove(Object) is called, not remove(int index)
    public void removeCaution(int shirtNumber) {
        cautioned.remove(Integer.valueOf(shirtNumber));
    }

    public void removeSendOff(int shirtNumber) {
        sentOff.remove(Integer.valueOf(shirtNumber));
    }

    @Override
    public String toString() {
        return name + " (" + code + ")";
    }
}

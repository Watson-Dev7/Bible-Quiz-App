package com.biblequiz.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class User {
    private String username;
    private int xp;
    private int hearts = 5;
    private long lastHeartRegenTime = System.currentTimeMillis();

    // Mark listeners transient, so they are not serialized into JSON.
    // Use lazy initialization (via getter) so deserialization won't leave them null.
    private transient List<XpChangeListener> xpListeners;
    private transient List<HeartChangeListener> heartListeners;

    public interface XpChangeListener {
        void onXpChanged(int newXp, int newLevel);
    }

    public interface HeartChangeListener {
        void onHeartsChanged(int newHeartCount);
    }

    public User() {
        // no-arg actor for frameworks (Gson may or may not call this)
        // we don't rely on actor-only initialization because Gson may allocate without calling it.
    }

    public User(String username, int xp) {
        this.username = username;
        this.xp = xp;
        // eager init is fine, but still keep lazy getters below
        ensureXpListeners();
        ensureHeartListeners();
    }

    // Lazy initializers (safe if Gson bypassed constructor)
    private List<XpChangeListener> ensureXpListeners() {
        if (xpListeners == null) xpListeners = new ArrayList<>();
        return xpListeners;
    }

    private List<HeartChangeListener> ensureHeartListeners() {
        if (heartListeners == null) heartListeners = new ArrayList<>();
        return heartListeners;
    }

    // basic getters / setters
    public String getUsername() { return username; }
    public int getXp() { return xp; }

    public int getHearts() { return hearts; }
    public void setHearts(int hearts) {
        this.hearts = Math.max(0, Math.min(hearts, 5));
        notifyHeartListeners();
    }

    public long getLastHeartRegenTime() { return lastHeartRegenTime; }
    public void setLastHeartRegenTime(long time) { this.lastHeartRegenTime = time; }

    //XP logic and notification
    public void addXp(int amount) {
        if (amount <= 0) return;
        this.xp += amount;
        notifyXpListeners();
    }

    private void notifyXpListeners() {
        List<XpChangeListener> listeners = ensureXpListeners();
        if (listeners.isEmpty()) return;
        int newLevel = getLevel();
        // iterate over a copy to avoid concurrent-modification if listeners add/remove
        for (XpChangeListener l : new ArrayList<>(listeners)) {
            try { l.onXpChanged(xp, newLevel); } catch (Exception ignored) {}
        }
    }

    public void addXpListener(XpChangeListener listener) {
        if (listener == null) return;
        List<XpChangeListener> listeners = ensureXpListeners();
        if (!listeners.contains(listener)) listeners.add(listener);
    }

    public void removeXpListener(XpChangeListener listener) {
        if (listener == null) return;
        List<XpChangeListener> listeners = ensureXpListeners();
        listeners.remove(listener);
    }

    //Heart logic and notification
    public void loseHeart() {
        hearts = Math.max(0, hearts - 1);
        notifyHeartListeners();
    }

    public void gainHeart() {
        hearts = Math.min(5, hearts + 1);
        notifyHeartListeners();
    }

    private void notifyHeartListeners() {
        List<HeartChangeListener> listeners = ensureHeartListeners();
        if (listeners.isEmpty()) return;
        for (HeartChangeListener l : new ArrayList<>(listeners)) {
            try { l.onHeartsChanged(hearts); } catch (Exception ignored) {}
        }
    }

    public void addHeartListener(HeartChangeListener listener) {
        if (listener == null) return;
        List<HeartChangeListener> listeners = ensureHeartListeners();
        if (!listeners.contains(listener)) listeners.add(listener);
    }

    public void removeHeartListener(HeartChangeListener listener) {
        if (listener == null) return;
        List<HeartChangeListener> listeners = ensureHeartListeners();
        listeners.remove(listener);
    }

    // level / regen logic
    public int getLevel() {
        return (xp / 1200) + 1; // linear leveling: 0-1199 => level 1
    }

    //Regenerates hearts every 2 minutes until hearts are 5
    public void regenerateHearts() {
        long now = System.currentTimeMillis();
        long elapsedMinutes = (now - lastHeartRegenTime) / (1000 * 60);
        if (elapsedMinutes >= 2 && hearts < 5) {
            int heartsToAdd = (int) (elapsedMinutes / 2);
            for (int i = 0; i < heartsToAdd && hearts < 5; i++) gainHeart();
            lastHeartRegenTime = now;
        }
    }
}

package com.yoav3577.bazaaranalyzer.core;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Corpse loot is counted from the chat message, but the same items also show up as a sack line or as a rise in your
 * inventory. Each counted reward is kept here for a while (in raw items, per family key) and taken off those later
 * gains, so nothing is counted twice. Client thread only.
 */
public final class LootCredit {
   public static final long KEEP_MS = 30000L;

   private record Entry(long raw, long until) {
   }

   private final Map<String, Entry> credit = new HashMap<>();

   /** count of this item (a bazaar id or a name) was counted from a loot message. */
   public void add(String id, long count, long now) {
      MiningItems.Hit h = MiningItems.byId(id);
      String k = h == null ? id : h.family().id();
      long raw = h == null ? count : count * h.raw();
      Entry e = this.credit.get(k);
      this.credit.put(k, new Entry(raw + (e != null && e.until > now ? e.raw : 0L), now + KEEP_MS));
   }

   /**
    * A gain of count of this item arrived (a sack line, an inventory rise): returns how much of it is new, in raw
    * items of its family, after taking off what a loot message already counted.
    */
   public long take(String id, long count, long now) {
      MiningItems.Hit h = MiningItems.byId(id);
      String k = h == null ? id : h.family().id();
      long raw = h == null ? count : count * h.raw();
      Entry e = this.credit.get(k);
      if (e == null || e.until <= now || raw <= 0L) {
         return raw;
      }

      long used = Math.min(raw, e.raw);
      if (used == e.raw) {
         this.credit.remove(k);
      } else {
         this.credit.put(k, new Entry(e.raw - used, e.until));
      }

      return raw - used;
   }

   public void clear() {
      this.credit.clear();
   }

   /** Drops expired entries. */
   public void expire(long now) {
      for (Iterator<Entry> it = this.credit.values().iterator(); it.hasNext(); ) {
         if (it.next().until <= now) {
            it.remove();
         }
      }
   }
}

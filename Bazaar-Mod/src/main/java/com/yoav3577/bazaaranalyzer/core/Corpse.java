package com.yoav3577.bazaaranalyzer.core;

import java.util.Locale;
import java.util.function.ToDoubleFunction;

/**
 * The Glacite Mineshaft corpse types by the name in Hypixel's loot message ("LAPIS CORPSE LOOT!") and the key each one
 * is opened with (Lapis needs none). Keys are bazaar items; a Tungsten or Umber key that is not on the bazaar is priced
 * from its forge recipe (192 Enchanted Tungsten / Umber + a Bejeweled Handle).
 */
public enum Corpse {
   LAPIS("Lapis", null, null, null),
   TUNGSTEN("Tungsten", "TUNGSTEN_KEY", "Tungsten Key", "ENCHANTED_TUNGSTEN"),
   UMBER("Umber", "UMBER_KEY", "Umber Key", "ENCHANTED_UMBER"),
   VANGUARD("Vanguard", "SKELETON_KEY", "Skeleton Key", null);

   public final String label;
   /** Bazaar id and name of the key, null for no key. */
   public final String keyId;
   public final String keyName;
   private final String craftId;

   Corpse(String label, String keyId, String keyName, String craftId) {
      this.label = label;
      this.keyId = keyId;
      this.keyName = keyName;
      this.craftId = craftId;
   }

   public boolean needsKey() {
      return this.keyId != null;
   }

   /** The type named in a loot header ("Tungsten", "TUNGSTEN"), or null. */
   public static Corpse byName(String name) {
      if (name != null) {
         String n = name.strip().toUpperCase(Locale.ROOT);
         for (Corpse c : values()) {
            if (c.name().equals(n)) {
               return c;
            }
         }
      }

      return null;
   }

   /** Coins one key costs (instant buy), NaN when unknown. price gives a bazaar id's coins, NaN or 0 = not on the bazaar. */
   public double keyPrice(ToDoubleFunction<String> price) {
      if (this.keyId == null) {
         return 0.0;
      }

      double p = price.applyAsDouble(this.keyId);
      if (p > 0.0 && Double.isFinite(p)) {
         return p;
      }

      if (this.craftId != null) {
         double each = price.applyAsDouble(this.craftId);
         double handle = price.applyAsDouble("BEJEWELED_HANDLE");
         if (each > 0.0 && handle > 0.0 && Double.isFinite(each) && Double.isFinite(handle)) {
            return 192 * each + handle;
         }
      }

      return Double.NaN;
   }
}

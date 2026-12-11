package com.yoav3577.bazaaranalyzer.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CorpseTest {
   private static List<CorpseLoot.Event> run(CorpseLoot r, long now, String... lines) {
      List<CorpseLoot.Event> out = new java.util.ArrayList<>();
      for (String l : lines) {
         out.addAll(r.feed(l, now));
      }

      return out;
   }

   @Test
   void readsHeaderAndRewards() {
      var ev = run(new CorpseLoot(), 0L, "§r§9§m-----------------------------", "§r§9§lLAPIS CORPSE LOOT! ",
         "§r§9§m-----------------------------", "§r§9Enchanted Lapis Lazuli Block §r§8x4", "§r§5Fine Amethyst Gemstone §8x12",
         "§r§aGlacite Powder §8x1,000", "§r§9§m-----------------------------", "§rSomeone: hello x5");
      assertEquals(3, ev.size());
      assertTrue(ev.get(0).header());
      assertEquals(Corpse.LAPIS, ev.get(0).corpse());
      assertEquals("Enchanted Lapis Lazuli Block", ev.get(1).name());
      assertEquals(4L, ev.get(1).count());
      assertEquals(12L, ev.get(2).count());
   }

   @Test
   void otherLayouts() {
      var r = new CorpseLoot();
      var ev = run(r, 0L, "TUNGSTEN CORPSE LOOT!", "  3x Enchanted Tungsten", "+2 Refined Umber", "Glacite Plushie", "-----------", "Enchanted Coal x9");
      assertEquals(Corpse.TUNGSTEN, ev.get(0).corpse());
      assertEquals(4, ev.size());
      assertEquals(3L, ev.get(1).count());
      assertEquals("Refined Umber", ev.get(2).name());
      assertFalse(ev.get(3).explicit());
      assertEquals(1L, ev.get(3).count());
   }

   @Test
   void oneMessageWithManyLinesAndTimeout() {
      var r = new CorpseLoot();
      var ev = r.feed("VANGUARD CORPSE LOOT!\nEnchanted Iron x2\n-----\nEnchanted Gold x1", 0L);
      assertEquals(2, ev.size());
      assertEquals(Corpse.VANGUARD, ev.get(0).corpse());
      r.feed("UMBER CORPSE LOOT!", 0L);
      assertTrue(r.feed("Enchanted Iron x2", 7000L).isEmpty());
   }

   @Test
   void keyPrices() {
      assertEquals(0.0, Corpse.LAPIS.keyPrice(id -> 5.0));
      assertEquals(100.0, Corpse.TUNGSTEN.keyPrice(id -> id.equals("TUNGSTEN_KEY") ? 100.0 : Double.NaN));
      assertEquals(192 * 10.0 + 7.0, Corpse.UMBER.keyPrice(id -> id.equals("ENCHANTED_UMBER") ? 10.0 : id.equals("BEJEWELED_HANDLE") ? 7.0 : Double.NaN));
      assertTrue(Double.isNaN(Corpse.VANGUARD.keyPrice(id -> Double.NaN)));
      assertEquals(Corpse.UMBER, Corpse.byName("umber"));
      assertNull(Corpse.byName("amber"));
   }

   @Test
   void sessionKeysCostAndForgePrices() {
      var s = new MiningSession();
      assertTrue(s.isEmpty());
      s.addKey(Corpse.TUNGSTEN, 2);
      s.addKey(Corpse.LAPIS, 5);
      s.addKey(Corpse.VANGUARD, 1);
      assertFalse(s.isEmpty());
      assertEquals(Map.of(Corpse.TUNGSTEN, 2L, Corpse.VANGUARD, 1L), s.keys());
      assertEquals(2 * 50.0 + 70.0, s.keyCost(id -> id.equals("TUNGSTEN_KEY") ? 50.0 : id.equals("SKELETON_KEY") ? 70.0 : Double.NaN));

      var t = new MiningSession();
      t.add("TUNGSTEN", 25600);
      java.util.function.ToDoubleFunction<String> price = id -> id.equals("TUNGSTEN") ? 1.0 : id.equals("REFINED_TUNGSTEN") ? 51200.0 : Double.NaN;
      assertEquals(25600.0, MiningSession.total(t.lines(MiningItems.Tier.NORMAL, false, price, k -> k)));
      assertEquals(51200.0, MiningSession.total(t.lines(MiningItems.Tier.NORMAL, true, price, k -> k)));
      var u = new MiningSession();
      u.add("MITHRIL_ORE", 100);
      assertEquals(MiningSession.total(u.lines(MiningItems.Tier.NORMAL, false, id -> 2.0, k -> k)), MiningSession.total(u.lines(MiningItems.Tier.NORMAL, true, id -> 2.0, k -> k)));
   }

   @Test
   void lootCreditStopsDoubleCounting() {
      var c = new LootCredit();
      c.add("ENCHANTED_TUNGSTEN", 2, 0L); // 320 raw
      assertEquals(0L, c.take("ENCHANTED_TUNGSTEN", 2, 1000L));
      c.add("DIAMOND", 5, 0L);
      assertEquals(3L, c.take("DIAMOND", 8, 1000L));
      assertEquals(4L, c.take("DIAMOND", 4, 1000L));
      c.add("DIAMOND", 5, 0L);
      assertEquals(4L, c.take("DIAMOND", 4, LootCredit.KEEP_MS + 1L));
      c.add("Glacite Plushie", 1, 0L);
      assertEquals(0L, c.take("Glacite Plushie", 1, 5L));
   }

   @Test
   void prefsRoundTripAndDefaults() {
      var d = MiningPrefs.DEFAULT;
      assertTrue(d.corpse(Corpse.LAPIS) && d.corpse(Corpse.TUNGSTEN) && d.corpse(Corpse.UMBER) && d.corpse(Corpse.VANGUARD));
      assertFalse(d.forgePrices());
      var p = d.withCorpse(Corpse.TUNGSTEN, false).withCorpse(Corpse.UMBER, false).withCorpse(Corpse.VANGUARD, false).withForgePrices(true);
      assertEquals(p, MiningPrefs.fromJson(p.toJson()));
      assertTrue(p.corpse(Corpse.LAPIS));
      assertFalse(p.trackKeys());
      assertTrue(p.withCorpse(Corpse.VANGUARD, true).trackKeys());
      assertEquals(d, MiningPrefs.fromJson("{\"enabled\":true}"));
   }

   @Test
   void sameTooltipOnSeveralPartsCountsOnce() {
      String h = "Added items:\n  +50 Fine Jade Gemstone (Gemstone Sack)";
      assertEquals(50L, SackMessage.changes(List.of(h, h, h)).get("Fine Jade Gemstone"));
   }
}

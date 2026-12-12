package com.yoav3577.bazaaranalyzer.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads Hypixel's corpse loot chat message line by line: a header ("LAPIS CORPSE LOOT!"), then one line per reward
 * ("Enchanted Lapis Block x4"), closed by a divider line. Lines are fed as they come; the block ends at a divider after
 * the first reward, after 20 lines or after 6 seconds. Client thread only; times are passed in.
 */
public final class CorpseLoot {
   /** header: corpse set, name null. Reward: name and count; explicit = it had an "xN" count (a bare name is a weaker match). */
   public record Event(Corpse corpse, String name, long count, boolean explicit) {
      public boolean header() {
         return this.name == null;
      }
   }

   private static final long WINDOW_MS = 6000L;
   private static final int MAX_LINES = 20;
   private static final Pattern HEADER = Pattern.compile("(?i)\\b(LAPIS|TUNGSTEN|UMBER|VANGUARD)\\s+CORPSE\\s+LOOT\\b");
   private static final Pattern DIVIDER = Pattern.compile("^[\\s\\-=_*~▬━─—•]{3,}$");
   private static final Pattern NAME_X_COUNT = Pattern.compile("^(.+?)\\s*[x×]\\s*([\\d,]+)$");
   private static final Pattern COUNT_X_NAME = Pattern.compile("^([\\d,]+)\\s*[x×]\\s*(.+)$");
   private static final Pattern PLUS_COUNT_NAME = Pattern.compile("^\\+([\\d,]+)\\s+(.+)$");
   private static final Pattern BARE = Pattern.compile("^[A-Za-z][A-Za-z' \\-]{2,40}$");

   private Corpse corpse;
   private long startedAt;
   private int lines;
   private int rewards;

   /** What this chat message (it may hold several lines) adds: a header, then rewards. */
   public List<Event> feed(String message, long now) {
      List<Event> out = new ArrayList<>();
      if (message == null) {
         return out;
      }

      for (String raw : SackMessage.plain(message).split("\\R")) {
         line(raw.strip(), now, out);
      }

      return out;
   }

   private void line(String line, long now, List<Event> out) {
      Matcher h = HEADER.matcher(line);
      if (h.find()) {
         this.corpse = Corpse.byName(h.group(1));
         this.startedAt = now;
         this.lines = 0;
         this.rewards = 0;
         out.add(new Event(this.corpse, null, 0L, true));
         return;
      }

      if (this.corpse == null) {
         return;
      }

      if (now - this.startedAt > WINDOW_MS || ++this.lines > MAX_LINES) {
         this.corpse = null;
         return;
      }

      if (line.isEmpty()) {
         return;
      }

      if (DIVIDER.matcher(line).matches()) {
         if (this.rewards > 0) {
            this.corpse = null;
         }

         return;
      }

      Event e = reward(this.corpse, line);
      if (e != null) {
         this.rewards++;
         out.add(e);
      }
   }

   /** One reward line, or null when it is not one (powder, coins and chat are skipped). */
   static Event reward(Corpse corpse, String line) {
      if (line.toLowerCase(Locale.ROOT).contains("powder") || line.indexOf(':') >= 0) {
         return null;
      }

      Matcher m = NAME_X_COUNT.matcher(line);
      if (m.matches()) {
         return event(corpse, m.group(1), m.group(2), true);
      }

      m = COUNT_X_NAME.matcher(line);
      if (m.matches()) {
         return event(corpse, m.group(2), m.group(1), true);
      }

      m = PLUS_COUNT_NAME.matcher(line);
      if (m.matches()) {
         return event(corpse, m.group(2), m.group(1), true);
      }

      return BARE.matcher(line).matches() ? event(corpse, line, "1", false) : null;
   }

   private static Event event(Corpse corpse, String name, String count, boolean explicit) {
      try {
         long n = Long.parseLong(count.replace(",", ""));
         String nm = name.strip();
         return n > 0L && !nm.isEmpty() ? new Event(corpse, nm, n, explicit) : null;
      } catch (NumberFormatException e) {
         return null;
      }
   }
}

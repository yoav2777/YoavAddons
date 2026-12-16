package com.yoav3577.bazaaranalyzer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;

/**
 * Asks the Price Checker app (Bazaar-Analyzer-dev/tools/price-model/app.py, run on this PC) what an AH item is worth:
 * its trained model, about twice as close to the sale price as core.Appraiser (notes/price-prediction.md).
 * null when the app is not running; then the old estimate stays. Call off the render thread (Appraisal.EXEC).
 */
final class PriceModel {
   static final int FIRST_PORT = 47870;
   static final int LAST_PORT = 47879;
   private static final long RETRY_MS = 60_000L;
   private static volatile int port;
   private static volatile long downUntil;

   private PriceModel() {
   }

   /** price/low/high in coins per item; sameSetup = recent sales of this exact setup; live = listings it looked at. */
   record Quote(double price, double low, double high, int sameSetup, int live) {
   }

   static Quote quote(String tag, String name, JsonObject nbt, int count) {
      if (System.currentTimeMillis() < downUntil) {
         return null;
      }

      JsonObject body = new JsonObject();
      body.addProperty("tag", tag);
      body.addProperty("name", name);
      body.add("nbt", nbt);
      body.addProperty("count", Math.max(1, count));
      for (int p = port != 0 ? port : FIRST_PORT; p <= (port != 0 ? port : LAST_PORT); p++) {
         try {
            // the first lookup of an item loads its week of sales (a few seconds), later ones are instant
            JsonObject o = JsonParser.parseString(Http.post("http://127.0.0.1:" + p + "/", body.toString(), 300, 60_000)).getAsJsonObject();
            port = p;
            if (!o.has("price")) {
               return null; // the app is up but has no sales for this item
            }

            return new Quote(o.get("price").getAsDouble(), o.get("low").getAsDouble(), o.get("high").getAsDouble(),
               o.has("same_setup") ? o.get("same_setup").getAsInt() : 0, o.has("live") ? o.get("live").getAsInt() : 0);
         } catch (IOException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("HTTP ")) {
               port = p;
               return null; // the app answered but failed on this item
            }
         } catch (RuntimeException e) {
            // answered but not with JSON: not the app
         }
      }

      port = 0;
      downUntil = System.currentTimeMillis() + RETRY_MS;
      return null;
   }
}

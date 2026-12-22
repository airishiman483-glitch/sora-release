package my.sora;
import android.content.SharedPreferences;
import org.json.*;

// AI editor: hanya boleh ubah rupa dan tetapan selamat. Kod, API key, model dan kebenaran tidak boleh disentuh.
class Editor {
  private static final String[] KEYS = {"color", "size", "alpha", "html", "alias", "checkin"};
  private static final String SYS = "You edit the SORA phone app. Reply with JSON only: {\"say\":\"short summary of the change in English\", plus ONLY the keys you change: \"color\":\"#RRGGBB\" accent, \"size\":50-160 widget dp, \"alpha\":30-100 widget opacity, \"html\":\"complete home screen HTML with inline CSS and JS, no external files; buttons may call sora.send('open youtube'); empty string restores the default screen\", \"alias\":\"nickname=App lines\", \"checkin\":\"HH:MM,HH:MM\"}. You cannot change keys, permissions, code or security. If asked for that, only say you cannot.";
  static JSONObject plan(SharedPreferences p, String request) throws Exception {
    StringBuilder now = new StringBuilder("CURRENT:\n");
    for (String k : KEYS) if (p.contains(k)) now.append(k).append(": ").append(Api.tail(String.valueOf(p.getAll().get(k)), 20000)).append('\n');
    return Api.ask(p, SYS, now + "REQUEST: " + request);
  }
  static boolean changes(JSONObject a) { for (String k : KEYS) if (a.has(k)) return true; return false; }
  static void apply(SharedPreferences p, JSONObject a) {
    JSONObject old = new JSONObject(); SharedPreferences.Editor e = p.edit();
    try {
      for (String k : KEYS) {
        if (!a.has(k)) continue;
        old.put(k, p.contains(k) ? p.getAll().get(k) : JSONObject.NULL);
        if (k.equals("color")) { String c = a.getString(k); if (c.matches("#[0-9a-fA-F]{6}")) e.putInt(k, android.graphics.Color.parseColor(c)); }
        else if (k.equals("size")) e.putInt(k, Math.max(50, Math.min(160, a.getInt(k))));
        else if (k.equals("alpha")) e.putInt(k, Math.max(30, Math.min(100, a.getInt(k))));
        else { String v = a.getString(k); if (v.length() <= 30000) e.putString(k, v); }
      }
    } catch (JSONException x) {}
    e.putString("undo", old.toString()).apply();
  }
  static boolean undo(SharedPreferences p) {
    try {
      JSONObject old = new JSONObject(p.getString("undo", "{}")); SharedPreferences.Editor e = p.edit();
      if (old.length() == 0) return false;
      for (String k : KEYS) {
        if (!old.has(k)) continue;
        Object v = old.get(k);
        if (v == JSONObject.NULL) e.remove(k); else if (v instanceof Integer) e.putInt(k, (Integer)v); else e.putString(k, String.valueOf(v));
      }
      e.remove("undo").apply(); return true;
    } catch (JSONException x) { return false; }
  }
  static void reset(SharedPreferences p) { p.edit().remove("html").remove("color").remove("size").remove("alpha").remove("undo").apply(); }
}

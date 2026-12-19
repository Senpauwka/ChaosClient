public final class AgentHarness {
 public static void main(String[] args) {
  eev client = eev.G();
  eeu keyboard = new eeu();
  keyboard.a(0L, 344, 0, 0, 0);
  if (client.y != null) throw new AssertionError("key release must not open the menu");
  keyboard.a(0L, 344, 0, 1, 0);
  if (client.y == null) throw new AssertionError("Right Shift did not open the menu");
  if (!"Chaos Client".equals(client.y.title.text)) throw new AssertionError("wrong screen title");
  if (!"dev.chaosclient.optifine.ChaosScreen".equals(client.y.getClass().getName())) throw new AssertionError("wrong screen class");
  client.y.a(new dzt(), 0, 0, 0.0f);
  if (egd.rectangles < 5) throw new AssertionError("screen panel was not rendered");
  if (!egd.DRAWN_TEXTS.contains("CHAOS CLIENT") || !egd.DRAWN_TEXTS.contains("VISUALS") || !egd.DRAWN_TEXTS.contains("PLAYER") || !egd.DRAWN_TEXTS.contains("WORLD")) throw new AssertionError("menu labels were not rendered");
  keyboard.a(0L, 344, 0, 1, 0);
  if (client.y != null) throw new AssertionError("Right Shift did not close the menu");
  System.out.println("CHAOS_CLIENT_AGENT_SMOKE_TEST_OK");
 }
}

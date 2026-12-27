package dev.chaosclient.optifine;
import java.lang.instrument.Instrumentation;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
public final class Bootstrap {
 private static volatile Path logFile;
 private Bootstrap() {}
 public static void premain(String args, Instrumentation instrumentation) {
  logFile = Path.of(System.getProperty("user.dir", "."), "chaosclient-optifine.log");
  log("Chaos Client OptiFine bootstrap started");
  log("Java=" + System.getProperty("java.version"));
  log("Target=Minecraft 1.19.0 standalone OptiFine");
  instrumentation.addTransformer(new KeyboardTransformer(), true);
  log("Keyboard transformer registered; waiting for official class eeu");
 }
 public static void onKey(int key, int action) {
  if (key == 344 && action == 1) {
   log("Right Shift key event received by Chaos Client bootstrap");
   ChaosScreenFactory.toggle();
  }
 }
 static void log(String message) {
  String line = "[" + Instant.now() + "] " + message + System.lineSeparator();
  try { Path target = logFile == null ? Path.of("chaosclient-optifine.log") : logFile; Files.writeString(target, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND); }
  catch (Exception ignored) { System.err.print(line); }
 }
}

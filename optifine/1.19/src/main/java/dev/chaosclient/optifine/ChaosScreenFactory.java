package dev.chaosclient.optifine;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
public final class ChaosScreenFactory implements Opcodes {
 private static volatile Class<?> screenClass;
 private static volatile ClassLoader gameLoader;
 private ChaosScreenFactory() {}
 public static void toggle() {
  try {
   Class<?> minecraft = findGameClass("eev");
   ClassLoader loader = minecraft.getClassLoader();
   Class<?> screenBase = Class.forName("ekj", true, loader);
   Object client = minecraft.getMethod("G").invoke(null);
   Field currentScreen = minecraft.getField("y");
   Method setScreen = minecraft.getMethod("a", screenBase);
   Class<?> generated = getScreenClass(loader);
   Object current = currentScreen.get(client);
   if (generated.isInstance(current)) {
    setScreen.invoke(client, new Object[]{null});
    Bootstrap.log("Chaos Client screen closed");
   } else {
    Object screen = generated.getConstructor().newInstance();
    setScreen.invoke(client, screen);
    Bootstrap.log("Chaos Client screen opened");
   }
  } catch (Throwable error) {
   Bootstrap.log("ERROR: could not toggle Chaos Client screen: " + error);
  }
 }
 private static Class<?> findGameClass(String name) throws ClassNotFoundException {
  ClassLoader context = Thread.currentThread().getContextClassLoader();
  if (context != null) try { return Class.forName(name, true, context); } catch (ClassNotFoundException ignored) {}
  ClassLoader own = ChaosScreenFactory.class.getClassLoader();
  return Class.forName(name, true, own);
 }
 private static Class<?> getScreenClass(ClassLoader loader) throws Exception {
  Class<?> cached = screenClass;
  if (cached != null && gameLoader == loader) return cached;
  synchronized (ChaosScreenFactory.class) {
   if (screenClass != null && gameLoader == loader) return screenClass;
   byte[] bytes = createScreenClass();
   Class<?> defined = new ScreenLoader(loader).define(bytes);
   gameLoader = loader;
   screenClass = defined;
   Bootstrap.log("Chaos Client custom Screen class generated");
   return defined;
  }
 }
 private static byte[] createScreenClass() {
  ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
  cw.visit(V17, ACC_PUBLIC | ACC_FINAL | ACC_SUPER, "dev/chaosclient/optifine/ChaosScreen", null, "ekj", null);
  MethodVisitor init = cw.visitMethod(ACC_PUBLIC, "<init>", "()V", null, null);
  init.visitCode();
  init.visitVarInsn(ALOAD, 0);
  init.visitLdcInsn("Chaos Client");
  init.visitMethodInsn(INVOKESTATIC, "rm", "a", "(Ljava/lang/String;)Lrm;", false);
  init.visitMethodInsn(INVOKESPECIAL, "ekj", "<init>", "(Lrm;)V", false);
  init.visitInsn(RETURN);
  init.visitMaxs(0, 0);
  init.visitEnd();

  MethodVisitor render = cw.visitMethod(ACC_PUBLIC, "a", "(Ldzt;IIF)V", null, null);
  render.visitCode();
  render.visitVarInsn(ALOAD, 0);
  render.visitVarInsn(ALOAD, 1);
  render.visitMethodInsn(INVOKEVIRTUAL, "ekj", "a_", "(Ldzt;)V", false);

  // Main panel, centered on the screen.
  fillRect(render, 1, -170, -95, 170, 95, 0xE6101420);
  fillRect(render, 1, -170, -95, 170, -92, 0xFF8B5CF6);
  // Three category tiles.
  fillRect(render, 1, -150, -5, -52, 35, 0xFF252B3A);
  fillRect(render, 1, -45, -5, 45, 35, 0xFF252B3A);
  fillRect(render, 1, 52, -5, 150, 35, 0xFF252B3A);
  // Accent markers.
  fillRect(render, 1, -150, -5, -147, 35, 0xFF8B5CF6);
  fillRect(render, 1, -45, -5, -42, 35, 0xFF8B5CF6);
  fillRect(render, 1, 52, -5, 55, 35, 0xFF8B5CF6);

  centeredText(render, "CHAOS CLIENT", -55, 0xFFFFFFFF);
  centeredText(render, "Standalone OptiFine | Minecraft 1.19.0", -32, 0xFFB8C0D4);
  centeredText(render, "VISUALS", 9, 0xFFFFFFFF);
  centeredText(render, "PLAYER", 9, 0xFFFFFFFF);
  centeredText(render, "WORLD", 9, 0xFFFFFFFF);
  centeredText(render, "Right Shift / ESC - close", 64, 0xFF9CA3AF);
  render.visitInsn(RETURN);
  render.visitMaxs(0, 0);
  render.visitEnd();
  cw.visitEnd();
  return cw.toByteArray();
 }
 private static void fillRect(MethodVisitor mv, int matrixLocal, int left, int top, int right, int bottom, int color) {
  mv.visitVarInsn(ALOAD, matrixLocal);
  centeredCoordinate(mv, "j", left);
  centeredCoordinate(mv, "k", top);
  centeredCoordinate(mv, "j", right);
  centeredCoordinate(mv, "k", bottom);
  mv.visitLdcInsn(color);
  mv.visitMethodInsn(INVOKESTATIC, "egd", "a", "(Ldzt;IIIII)V", false);
 }
 private static void centeredCoordinate(MethodVisitor mv, String field, int offset) {
  mv.visitVarInsn(ALOAD, 0);
  mv.visitFieldInsn(GETFIELD, "ekj", field, "I");
  mv.visitInsn(ICONST_2);
  mv.visitInsn(IDIV);
  if (offset != 0) {
   if (offset >= -128 && offset <= 127) mv.visitIntInsn(BIPUSH, offset);
   else mv.visitIntInsn(SIPUSH, offset);
   mv.visitInsn(IADD);
  }
 }
 private static void centeredText(MethodVisitor mv, String value, int yOffset, int color) {
  mv.visitVarInsn(ALOAD, 1);
  mv.visitVarInsn(ALOAD, 0);
  mv.visitFieldInsn(GETFIELD, "ekj", "e", "Leev;");
  mv.visitFieldInsn(GETFIELD, "eev", "h", "Legb;");
  mv.visitLdcInsn(value);
  mv.visitVarInsn(ALOAD, 0);
  mv.visitFieldInsn(GETFIELD, "ekj", "j", "I");
  mv.visitInsn(ICONST_2);
  mv.visitInsn(IDIV);
  mv.visitVarInsn(ALOAD, 0);
  mv.visitFieldInsn(GETFIELD, "ekj", "k", "I");
  mv.visitInsn(ICONST_2);
  mv.visitInsn(IDIV);
  if (yOffset != 0) {
   mv.visitIntInsn(BIPUSH, yOffset);
   mv.visitInsn(IADD);
  }
  mv.visitLdcInsn(color);
  mv.visitMethodInsn(INVOKESTATIC, "egd", "a", "(Ldzt;Legb;Ljava/lang/String;III)V", false);
 }
 private static final class ScreenLoader extends ClassLoader {
  ScreenLoader(ClassLoader parent) { super(parent); }
  Class<?> define(byte[] bytes) { return defineClass("dev.chaosclient.optifine.ChaosScreen", bytes, 0, bytes.length); }
 }
}

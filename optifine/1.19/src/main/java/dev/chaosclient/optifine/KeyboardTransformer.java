package dev.chaosclient.optifine;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import java.lang.instrument.ClassFileTransformer;
import java.security.ProtectionDomain;
public final class KeyboardTransformer implements ClassFileTransformer {
 private static final String TARGET_CLASS = "eeu", TARGET_METHOD = "a", TARGET_DESC = "(JIIII)V";
 private volatile boolean transformed;
 @Override public byte[] transform(ClassLoader loader, String className, Class<?> redef, ProtectionDomain domain, byte[] bytes) {
  if (className == null || !TARGET_CLASS.equals(className) || transformed) return null;
  try {
   ClassNode node = new ClassNode(); new ClassReader(bytes).accept(node, 0);
   for (MethodNode method : node.methods) if (TARGET_METHOD.equals(method.name) && TARGET_DESC.equals(method.desc)) {
    // Instance method: this=0, long window=1-2, key=3, scancode=4, action=5, modifiers=6.
    InsnList hook = new InsnList(); hook.add(new VarInsnNode(Opcodes.ILOAD, 3)); hook.add(new VarInsnNode(Opcodes.ILOAD, 5));
    hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "dev/chaosclient/optifine/Bootstrap", "onKey", "(II)V", false));
    method.instructions.insert(hook); ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS); node.accept(writer); transformed = true;
    Bootstrap.log("SUCCESS: injected key hook into " + className + "." + TARGET_METHOD + TARGET_DESC); return writer.toByteArray();
   }
   Bootstrap.log("ERROR: keyboard class found but expected method a(JIIII)V was not found");
  } catch (Throwable error) { Bootstrap.log("ERROR: keyboard transformation failed: " + error); }
  return null;
 }
}

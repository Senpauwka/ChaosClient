package dev.chaosclient.optifine;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.lang.instrument.ClassFileTransformer;
import java.security.ProtectionDomain;

/**
 * Hooks Minecraft 1.19's GLFW keyboard callback.
 *
 * OptiFine can alter/patch obfuscated classes, so the transformer first checks
 * the known official 1.19 name and then falls back to the Keyboard class shape:
 * an instance callback (JIIII)V plus a MinecraftClient field/constructor.
 */
public final class KeyboardTransformer implements ClassFileTransformer {
    private static final String TARGET_CLASS = "eeu";
    private static final String TARGET_DESC = "(JIIII)V";
    private static final String CLIENT_DESC = "Leev;";
    private volatile boolean transformed;

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> redef,
                            ProtectionDomain domain, byte[] bytes) {
        if (className == null || bytes == null || transformed) return null;

        try {
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, 0);

            boolean knownName = TARGET_CLASS.equals(className);
            boolean keyboardShape = false;
            for (FieldNode field : node.fields) {
                if (CLIENT_DESC.equals(field.desc)) {
                    keyboardShape = true;
                    break;
                }
            }
            if (!keyboardShape) {
                for (MethodNode candidate : node.methods) {
                    if ("<init>".equals(candidate.name)
                            && ("(" + CLIENT_DESC + ")V").equals(candidate.desc)) {
                        keyboardShape = true;
                        break;
                    }
                }
            }

            if (!knownName && !keyboardShape) return null;

            for (MethodNode method : node.methods) {
                if (!TARGET_DESC.equals(method.desc)) continue;

                // Instance callback: this=0, window=1..2, key=3,
                // scancode=4, action=5, modifiers=6.
                int keySlot = (method.access & Opcodes.ACC_STATIC) != 0 ? 2 : 3;
                int actionSlot = (method.access & Opcodes.ACC_STATIC) != 0 ? 4 : 5;

                InsnList hook = new InsnList();
                hook.add(new VarInsnNode(Opcodes.ILOAD, keySlot));
                hook.add(new VarInsnNode(Opcodes.ILOAD, actionSlot));
                hook.add(new MethodInsnNode(
                        Opcodes.INVOKESTATIC,
                        "dev/chaosclient/optifine/Bootstrap",
                        "onKey",
                        "(II)V",
                        false
                ));

                method.instructions.insert(hook);
                ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
                node.accept(writer);
                transformed = true;
                Bootstrap.log("SUCCESS: injected Right Shift hook into "
                        + className + "." + method.name + method.desc
                        + (knownName ? " (official 1.19 class name)" : " (structural fallback)"));
                return writer.toByteArray();
            }

            if (knownName || keyboardShape) {
                Bootstrap.log("Keyboard candidate " + className
                        + " found, but callback descriptor (JIIII)V is absent");
            }
        } catch (Throwable error) {
            Bootstrap.log("ERROR: keyboard transformation failed for "
                    + className + ": " + error);
        }
        return null;
    }
}

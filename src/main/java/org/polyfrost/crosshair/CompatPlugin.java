package org.polyfrost.crosshair;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.polyfrost.mixin.PolyfrostMixinPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class CompatPlugin extends PolyfrostMixinPlugin {

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        for (MethodNode method : targetClass.methods) {
            if (!method.name.contains("$entitycrosshair$") || !method.desc.endsWith(")V")) continue;
            if (method.instructions.getFirst() instanceof MethodInsnNode first && first.name.equals("overriding")) continue;
            InsnList guard = new InsnList();
            LabelNode proceed = new LabelNode();
            guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "org/polyfrost/crosshair/Compat", "overriding", "()Z", false));
            guard.add(new JumpInsnNode(Opcodes.IFEQ, proceed));
            guard.add(new InsnNode(Opcodes.RETURN));
            guard.add(proceed);
            method.instructions.insert(guard);
        }
    }
}

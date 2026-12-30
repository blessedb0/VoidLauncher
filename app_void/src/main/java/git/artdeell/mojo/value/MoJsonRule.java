package git.artdeell.mojo.value;

import git.artdeell.voidlauncher.minecraft.VoidMinecraftRule;

/** @deprecated Use the VOID-owned Minecraft rule evaluator. */
@Deprecated
public class MoJsonRule {
    public String action;
    public OSDescriptor os;

    public int getPrecedenceLevel() {
        return toVoidRule().getPrecedenceLevel();
    }

    public boolean matches() {
        return toVoidRule().matches();
    }

    public static String ruleSetCheck(MoJsonRule[] rules) {
        if (rules == null) return "disallow";
        VoidMinecraftRule[] converted = new VoidMinecraftRule[rules.length];
        for (int i = 0; i < rules.length; i++) {
            converted[i] = rules[i] == null ? null : rules[i].toVoidRule();
        }
        return VoidMinecraftRule.ruleSetCheck(converted);
    }

    private VoidMinecraftRule toVoidRule() {
        VoidMinecraftRule rule = new VoidMinecraftRule();
        rule.action = action;
        rule.os = os;
        return rule;
    }

    public static class OSDescriptor extends VoidMinecraftRule.OSDescriptor {
    }
}

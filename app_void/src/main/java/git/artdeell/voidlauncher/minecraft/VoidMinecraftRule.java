package git.artdeell.voidlauncher.minecraft;

import git.artdeell.voidlauncher.VoidArchitecture;

/** VOID-owned evaluator for Minecraft library allow/disallow rules. */
public class VoidMinecraftRule {
    public String action;
    public OSDescriptor os;

    public int getPrecedenceLevel() {
        return os == null ? 1 : 1 + os.getPrecedenceLevel();
    }

    public boolean matches() {
        return os == null || os.matches();
    }

    public static String ruleSetCheck(VoidMinecraftRule[] rules) {
        int precedenceLevel = 0;
        String result = "disallow";
        if (rules == null) return result;
        for (VoidMinecraftRule rule : rules) {
            if (rule == null) continue;
            int ruleLevel = rule.getPrecedenceLevel();
            if (ruleLevel <= precedenceLevel) continue;
            if (rule.matches()) result = rule.action;
            precedenceLevel = ruleLevel;
        }
        return result;
    }

    public static class OSDescriptor {
        public String name;
        public String version;
        public String arch;

        public int getPrecedenceLevel() {
            int precedence = 0;
            if (name != null) precedence += 1;
            if (version != null) precedence += 2;
            if (arch != null) precedence += 3;
            return precedence;
        }

        private static boolean propertyMatches(String value, String expected) {
            return value == null || value.equals(expected);
        }

        public boolean matches() {
            // Version matching is intentionally deferred until launcher metadata defines its semantics.
            return propertyMatches(name, "linux")
                    && propertyMatches(arch, VoidArchitecture.archAsString(
                            VoidArchitecture.getDeviceArchitecture()))
                    && version == null;
        }
    }
}

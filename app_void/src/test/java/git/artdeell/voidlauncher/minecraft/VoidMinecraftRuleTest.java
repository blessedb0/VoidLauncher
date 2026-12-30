package git.artdeell.voidlauncher.minecraft;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class VoidMinecraftRuleTest {
    @Test
    public void appliesHighestPrecedenceMatchingRule() {
        VoidMinecraftRule general = new VoidMinecraftRule();
        general.action = "allow";

        VoidMinecraftRule versionSpecific = new VoidMinecraftRule();
        versionSpecific.action = "disallow";
        versionSpecific.os = new VoidMinecraftRule.OSDescriptor();
        versionSpecific.os.version = "10.0";

        assertEquals("allow", VoidMinecraftRule.ruleSetCheck(
                new VoidMinecraftRule[]{general, versionSpecific}));
    }

    @Test
    public void keepsFirstRuleWhenPrecedenceIsEqual() {
        VoidMinecraftRule first = new VoidMinecraftRule();
        first.action = "allow";
        VoidMinecraftRule second = new VoidMinecraftRule();
        second.action = "disallow";

        assertEquals("allow", VoidMinecraftRule.ruleSetCheck(
                new VoidMinecraftRule[]{first, second}));
    }

    @Test
    public void defaultsToDisallowWhenNoRuleMatches() {
        assertEquals("disallow", VoidMinecraftRule.ruleSetCheck(new VoidMinecraftRule[0]));
        assertEquals("disallow", VoidMinecraftRule.ruleSetCheck(null));
    }
}

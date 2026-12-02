package com.example.taczbodyfix;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(TaczBodyFix.MOD_ID)
public class TaczBodyFix {
    public static final String MOD_ID = "taczbodyfix";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TaczBodyFix() {
        LOGGER.info("[taczbodyfix] loaded. Add -Dtaczbodyfix.debug=true to the JVM args to log what TACZ changes.");
    }
}

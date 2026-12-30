package no.schemplace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class CrafterPattern {
    public static final boolean[] enabled = {true, true, true, true, true, true, true, true, true};
    public static boolean auto = false;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("schemplace.txt");

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            String s = Files.readString(FILE).trim();
            if (s.length() != 10) return;
            for (int i = 0; i < 9; i++) enabled[i] = s.charAt(i) == '1';
            auto = s.charAt(9) == '1';
        } catch (IOException e) {
            System.err.println("SchemPlace: kunne ikke lese config: " + e);
        }
    }

    public static void save() {
        StringBuilder s = new StringBuilder();
        for (boolean b : enabled) s.append(b ? '1' : '0');
        s.append(auto ? '1' : '0');
        try {
            Files.writeString(FILE, s);
        } catch (IOException e) {
            System.err.println("SchemPlace: kunne ikke lagre config: " + e);
        }
    }
}

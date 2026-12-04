package com.acme.invoicing;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/**
 * Runs the shaded jar the way the README does: {@code java -jar target/invoicing.jar}
 * with no locale provider, no {@code --add-opens}, and no launcher script.
 */
public class PackagedJarIT {
    @Test
    public void rendersFrenchInvoice() throws Exception {
        assertBareJar(new String[] {"render", "samples/order-1001.csv"}, golden("/golden/order-1001.txt"));
    }

    @Test
    public void rendersSwissInvoice() throws Exception {
        assertBareJar(new String[] {"render", "samples/order-1002.csv"}, golden("/golden/order-1002.txt"));
    }

    @Test
    public void rendersAmericanInvoice() throws Exception {
        assertBareJar(new String[] {"render", "samples/order-1003.csv"}, golden("/golden/order-1003.txt"));
    }

    @Test
    public void rendersBritishInvoice() throws Exception {
        assertBareJar(new String[] {"render", "samples/order-1004.csv"}, golden("/golden/order-1004.txt"));
    }

    @Test
    public void summaryPrintsCurrencyTextAndListCapacity() throws Exception {
        assertBareJar(new String[] {"summary", "samples"}, golden("/golden/summary.txt"));
    }

    private static void assertBareJar(String[] args, byte[] expected) throws Exception {
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        List<String> command = new ArrayList<>();
        command.add(java.toString());
        command.add("-jar");
        command.add("target/invoicing.jar");
        command.addAll(Arrays.asList(args));
        assertEquals(Arrays.asList("-jar", "target/invoicing.jar"), command.subList(1, 3));
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(Path.of("").toAbsolutePath().toFile());
        Map<String, String> env = builder.environment();
        env.remove("JAVA_TOOL_OPTIONS");
        env.remove("_JAVA_OPTIONS");
        env.remove("JDK_JAVA_OPTIONS");
        Process process = builder.start();
        byte[] out = read(process.getInputStream());
        byte[] err = read(process.getErrorStream());
        int code = process.waitFor();
        String shown = new String(out, StandardCharsets.UTF_8);
        assertEquals("bare jar failed: " + command + "\n" + new String(err, StandardCharsets.UTF_8) + shown, 0, code);
        assertEquals("stderr from " + command, "", new String(err, StandardCharsets.UTF_8));
        assertArrayEquals("bare jar mismatch for " + command + ":\n" + shown, expected, out);
    }

    private static byte[] golden(String resource) throws Exception {
        try (InputStream in = PackagedJarIT.class.getResourceAsStream(resource)) {
            return read(in);
        }
    }

    private static byte[] read(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int n;
        while ((n = in.read(buffer)) > 0) {
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }
}

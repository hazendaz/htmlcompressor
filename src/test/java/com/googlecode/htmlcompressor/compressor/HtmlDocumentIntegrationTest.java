/*
 *    Copyright 2009-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package com.googlecode.htmlcompressor.compressor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;

/**
 * The Class HtmlDocumentIntegrationTest.
 */
class HtmlDocumentIntegrationTest {

    /** The resources. */
    private static final Path RESOURCES = Path.of("src/test/resources/html");

    /**
     * Instantiates a new html document integration test.
     */
    HtmlDocumentIntegrationTest() {
    }

    /**
     * Compress document with yui.
     *
     * @throws IOException
     *             the io exception
     */
    @Test
    void compressDocumentWithYui() throws IOException {
        verifyDocument("YUI", new YuiJavaScriptCompressor(), "testCompleteDocumentYuiResult.html");
    }

    /**
     * Compress document with closure.
     *
     * @throws IOException
     *             the io exception
     */
    @Test
    void compressDocumentWithClosure() throws IOException {
        verifyDocument("Closure", new ClosureJavaScriptCompressor(), "testCompleteDocumentClosureResult.html");
    }

    /**
     * Verify document.
     *
     * @param engine
     *            the engine
     * @param javascript
     *            the javascript
     * @param expectedFile
     *            the expected file
     *
     * @throws IOException
     *             the io exception
     */
    private void verifyDocument(String engine, Compressor javascript, String expectedFile) throws IOException {
        String original = readFixture("testCompleteDocument.html");
        HtmlCompressor compressor = new HtmlCompressor();
        compressor.setCompressJavaScript(true);
        List<String> scriptInputs = new ArrayList<>();
        compressor.setJavaScriptCompressor(source -> {
            scriptInputs.add(source);
            return javascript.compress(source);
        });
        compressor.setRemoveIntertagSpaces(true);
        compressor.setGenerateStatistics(true);

        String compressed = compressor.compress(original);
        assertNotNull(compressed);
        int originalBytes = original.getBytes(StandardCharsets.UTF_8).length;
        int compressedBytes = compressed.getBytes(StandardCharsets.UTF_8).length;
        int saved = originalBytes - compressedBytes;
        HtmlCompressorStatistics statistics = compressor.getStatistics();
        System.out.printf(Locale.ROOT,
                "=== HtmlCompressor Integration Test: %s ===%n" + "Original HTML size:   %d bytes (UTF-8)%n"
                        + "Compressed HTML size: %d bytes (UTF-8)%n" + "Bytes saved:          %d bytes%n"
                        + "Compression:          %.2f%%%n" + "Inline script characters: %d -> %d%n"
                        + "%n--- Original HTML ---%n%s%n--- Compressed HTML ---%n%s%n",
                engine, originalBytes, compressedBytes, saved, 100.0 * saved / originalBytes,
                statistics.getOriginalMetrics().getInlineScriptSize(),
                statistics.getCompressedMetrics().getInlineScriptSize(), original, compressed);

        assertFalse(compressed.isEmpty());
        assertTrue(compressedBytes < originalBytes);
        assertTrue(compressed.startsWith("<!DOCTYPE html><html lang=\"en\"><head>"));
        assertTrue(compressed.endsWith("</body></html>"));
        assertTrue(compressed.contains("<title>Compression demonstration</title>"));
        assertTrue(compressed.contains("<main class=\"content\" data-page=\"demo\">"));
        assertTrue(compressed.contains("<p id=\"status\">Waiting for updates.</p>"));
        assertTrue(compressed.contains("<script src=\"/assets/external.js\" defer></script>"));
        assertTrue(compressed.contains("<script type=\"application/json\" id=\"settings\">\n"
                + "      { \"message\": \"keep  these spaces\", \"enabled\": true }\n    </script>"));
        assertFalse(compressed.contains("This comment should disappear"));

        String format = scriptContent(compressed, "format-script");
        String update = scriptContent(compressed, "update-script");
        assertEquals(List.of(scriptContent(original, "format-script"), scriptContent(original, "update-script")),
                scriptInputs);
        assertNotEquals(scriptContent(original, "format-script"), format);
        assertNotEquals(scriptContent(original, "update-script"), update);
        assertFalse(format.contains("Format the label"));
        assertFalse(update.contains("Update text only"));
        assertTrue(statistics.getCompressedMetrics().getInlineScriptSize() < statistics.getOriginalMetrics()
                .getInlineScriptSize());
        assertScriptBehavior(format, update);
        assertEquals(readFixture(expectedFile), compressed + "\n");
    }

    /**
     * Read fixture.
     *
     * @param filename
     *            the filename
     *
     * @return the string
     *
     * @throws IOException
     *             the io exception
     */
    private String readFixture(String filename) throws IOException {
        return Files.readString(RESOURCES.resolve(filename), StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    /**
     * Script content.
     *
     * @param html
     *            the html
     * @param id
     *            the id
     *
     * @return the string
     */
    private String scriptContent(String html, String id) {
        Matcher matcher = Pattern.compile("<script id=\"" + Pattern.quote(id) + "\">(.*?)</script>", Pattern.DOTALL)
                .matcher(html);
        assertTrue(matcher.find(), "Missing script " + id);
        String content = matcher.group(1);
        assertFalse(matcher.find(), "Duplicate script " + id);
        return content;
    }

    /**
     * Assert script behavior.
     *
     * @param format
     *            the format
     * @param update
     *            the update
     */
    private void assertScriptBehavior(String format, String update) {
        try (Context context = Context.enter()) {
            Scriptable scope = context.initStandardObjects();
            context.evaluateString(scope,
                    "var window = {}; var element = {textContent: ''};"
                            + "var document = {getElementById: function(id) {"
                            + " if (id !== 'status') throw Error('unexpected id'); return element; }};",
                    "dom-stub", 1, null);
            context.evaluateString(scope, format, "format-script", 1, null);
            context.evaluateString(scope, update, "update-script", 1, null);
            assertEquals("Café <ready> & waiting: 2 items",
                    Context.toString(context.evaluateString(scope, "element.textContent", "check", 1, null)));
            assertEquals("Café <ready> & waiting: 1 item", Context.toString(
                    context.evaluateString(scope, "window.updateStatus(1); element.textContent", "check", 1, null)));
            assertEquals("No items", Context.toString(
                    context.evaluateString(scope, "window.updateStatus(-1); element.textContent", "check", 1, null)));
        }
    }
}

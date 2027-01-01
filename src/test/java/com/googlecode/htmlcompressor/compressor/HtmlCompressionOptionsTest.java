/*
 *    Copyright 2009-2027 the original author or authors.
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
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * The Class HtmlCompressionOptionsTest.
 */
class HtmlCompressionOptionsTest {

    /**
     * Returns null and empty html unchanged.
     */
    @Test
    void returnsNullAndEmptyHtmlUnchanged() {
        HtmlCompressor html = new HtmlCompressor();
        assertNull(html.compress(null));
        assertEquals("", html.compress(""));
    }

    /**
     * Counts preserved scripts line breaks and compressed conditional comments.
     */
    @Test
    void countsPreservedScriptsLineBreaksAndCompressedConditionalComments() {
        HtmlCompressor html = new HtmlCompressor();
        html.setGenerateStatistics(true);
        html.setPreserveLineBreaks(true);
        String script = "var  x = 1;";
        String prefix = "<script type=\"application/javascript\">" + script + "</script>\n";
        String comment = "<!--[if IE]><p>legacy browser</p><![endif]-->";
        assertEquals(prefix + comment, html.compress(prefix + "<!--[if IE]><p>legacy  browser</p><![endif]-->"));

        HtmlCompressorStatistics stats = html.getStatistics();
        assertEquals(script.length(), stats.getOriginalMetrics().getInlineScriptSize());
        assertEquals(script.length(), stats.getCompressedMetrics().getInlineScriptSize());
        assertEquals((script + "\n" + comment).length(), stats.getPreservedSize());
    }

    /**
     * Instantiates a new html compression options test.
     */
    HtmlCompressionOptionsTest() {
    }

    /**
     * Counts preserved content without tags or skip markers.
     */
    @Test
    void countsPreservedContentWithoutTagsOrSkipMarkers() {
        HtmlCompressor html = new HtmlCompressor();
        html.setGenerateStatistics(true);
        html.setPreservePatterns(List.of(HtmlCompressor.SERVER_SCRIPT_TAG_PATTERN));
        String blocks = "<pre>a  b</pre><textarea>c  d</textarea><% e  f %>";
        assertEquals(blocks + "g  h", html.compress(blocks + "<!--{{{-->g  h<!--}}}-->"));
        assertEquals("a  bc  d<% e  f %>g  h".length(), html.getStatistics().getPreservedSize());
    }

    /**
     * Tracks inline sizes across successive compressions.
     */
    @Test
    void tracksInlineSizesAcrossSuccessiveCompressions() {
        HtmlCompressor html = new HtmlCompressor();
        html.setGenerateStatistics(true);
        String style = "p { color: red; }";
        String event = "javascript: run()";
        String input = "<style>" + style + "</style><input checked=\"checked\" onclick='" + event + "'>";
        assertEquals(input, html.compress(input));
        HtmlCompressorStatistics stats = html.getStatistics();
        assertEquals(style.length() + event.length(), stats.getPreservedSize());
        assertEquals(style.length(), stats.getCompressedMetrics().getInlineStyleSize());
        assertEquals(event.length(), stats.getCompressedMetrics().getInlineEventSize());

        html.setSimpleBooleanAttributes(true);
        html.setRemoveJavaScriptProtocol(true);
        html.setCompressCss(true);
        assertEquals("<style>p{color:red}</style><input checked onclick='run()'>", html.compress(input));
        stats = html.getStatistics();
        assertEquals(style.length(), stats.getOriginalMetrics().getInlineStyleSize());
        assertEquals(event.length(), stats.getOriginalMetrics().getInlineEventSize());
        assertEquals("p{color:red}".length(), stats.getCompressedMetrics().getInlineStyleSize());
        assertEquals("run()".length(), stats.getCompressedMetrics().getInlineEventSize());
        assertEquals("run()".length(), stats.getPreservedSize());
    }

    /**
     * Applies spacing presets and resets with empty list.
     */
    @Test
    void appliesSpacingPresetsAndResetsWithEmptyList() {
        HtmlCompressor html = new HtmlCompressor();
        String input = "<p> x </p><h1> y </h1><b> z </b>";
        html.setRemoveSurroundingSpaces(HtmlCompressor.BLOCK_TAGS_MIN);
        assertEquals("<p>x</p><h1> y </h1><b> z </b>", html.compress(input));
        html.setRemoveSurroundingSpaces(HtmlCompressor.BLOCK_TAGS_MAX);
        assertEquals("<p>x</p><h1>y</h1><b> z </b>", html.compress(input));
        html.setRemoveSurroundingSpaces(HtmlCompressor.ALL_TAGS);
        assertEquals("<p>x</p><h1>y</h1><b>z</b>", html.compress(input));
        html.setRemoveSurroundingSpaces("");
        assertNull(html.getRemoveSurroundingSpaces());
        assertEquals(input, html.compress(input));
    }

    /**
     * Passes options to default compressors and restores cdata.
     */
    @Test
    void passesOptionsToDefaultCompressorsAndRestoresCdata() {
        HtmlCompressor html = new HtmlCompressor();
        html.setCompressJavaScript(true);
        html.setCompressCss(true);
        html.setYuiJsNoMunge(true);
        html.setYuiJsPreserveAllSemiColons(true);
        html.setYuiJsDisableOptimizations(true);
        html.setYuiJsLineBreak(80);
        html.setYuiCssLineBreak(90);
        html.setYuiErrorReporter(new YuiJavaScriptCompressor.DefaultErrorReporter());

        assertEquals("<script><![CDATA[var x=1;]]></script><style><![CDATA[p{color:red}]]></style>",
                html.compress("<script><![CDATA[var x = 1;]]></script><style><![CDATA[p { color: red; }]]></style>"));
        YuiJavaScriptCompressor js = assertInstanceOf(YuiJavaScriptCompressor.class, html.getJavaScriptCompressor());
        assertTrue(js.isNoMunge());
        assertTrue(js.isPreserveAllSemiColons());
        assertTrue(js.isDisableOptimizations());
        assertEquals(80, js.getLineBreak());
        assertSame(html.getYuiErrorReporter(), js.getErrorReporter());
        assertEquals(90, assertInstanceOf(YuiCssCompressor.class, html.getCssCompressor()).getLineBreak());
    }
}

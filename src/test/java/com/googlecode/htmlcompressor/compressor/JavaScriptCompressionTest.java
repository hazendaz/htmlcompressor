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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.javascript.jscomp.CompilationLevel;
import com.google.javascript.jscomp.CompilerOptions;
import com.google.javascript.jscomp.SourceFile;
import com.google.javascript.jscomp.WarningLevel;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mozilla.javascript.EvaluatorException;

/**
 * The Class JavaScriptCompressionTest.
 */
class JavaScriptCompressionTest {

    /**
     * Instantiates a new java script compression test.
     */
    JavaScriptCompressionTest() {
    }

    /**
     * Advanced compilation preserves external api.
     */
    @Test
    void advancedCompilationPreservesExternalApi() {
        ClosureJavaScriptCompressor js = new ClosureJavaScriptCompressor(CompilationLevel.ADVANCED_OPTIMIZATIONS);
        CompilerOptions options = new CompilerOptions();
        options.setEmitUseStrict(false);
        js.setCompilerOptions(options);
        js.setWarningLevel(WarningLevel.QUIET);
        js.setCustomExternsOnly(true);
        js.setExterns(List.of(SourceFile.fromCode("api.js", "function publish(value) {}")));

        assertEquals("publish(3);", js.compress("function add(a,b) { return a+b; } publish(add(1,2));"));
        assertEquals(CompilationLevel.ADVANCED_OPTIMIZATIONS, js.getCompilationLevel());
        assertSame(options, js.getCompilerOptions());
        assertEquals(WarningLevel.QUIET, js.getWarningLevel());
        assertTrue(js.isCustomExternsOnly());
        assertEquals("api.js", js.getExterns().get(0).getName());
    }

    /**
     * Advanced compilation without externs removes unused code.
     */
    @Test
    void advancedCompilationWithoutExternsRemovesUnusedCode() {
        ClosureJavaScriptCompressor js = new ClosureJavaScriptCompressor();
        js.setCompilationLevel(CompilationLevel.ADVANCED_OPTIMIZATIONS);
        js.setCustomExternsOnly(true);
        js.getCompilerOptions().setEmitUseStrict(false);
        assertEquals("", js.compress("function unused() { return 42; }"));
    }

    /**
     * Closure returns original source on syntax error.
     */
    @Test
    void closureReturnsOriginalSourceOnSyntaxError() {
        String invalid = "var missing = ;";
        assertEquals(invalid, new ClosureJavaScriptCompressor().compress(invalid));
    }

    /**
     * Yui reports syntax errors.
     */
    @Test
    void yuiReportsSyntaxErrors() {
        YuiJavaScriptCompressor js = new YuiJavaScriptCompressor();
        assertInstanceOf(YuiJavaScriptCompressor.DefaultErrorReporter.class, js.getErrorReporter());
        assertThrows(EvaluatorException.class, () -> js.compress("var missing = ;"));
    }

    /**
     * Reporter handles missing source information.
     */
    @Test
    void reporterHandlesMissingSourceInformation() {
        YuiJavaScriptCompressor.DefaultErrorReporter reporter = new YuiJavaScriptCompressor.DefaultErrorReporter();
        reporter.warning("unknown location", null, -1, null, -1);
        reporter.warning("missing source", "test.js", 1, null, 2);
        reporter.warning("unused variable", "test.js", 1, "var x;", 4);
        assertEquals("no location", reporter.runtimeError("no location", null, -1, null, -1).getMessage());
        assertEquals("missing source", reporter.runtimeError("missing source", "test.js", 1, null, 2).getMessage());
        assertEquals("unexpected token", reporter.runtimeError("unexpected token", "test.js", 1, "!", 0).getMessage());
    }
}

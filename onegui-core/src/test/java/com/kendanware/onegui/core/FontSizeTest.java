/*
 * Copyright (c) 2015 Kendanware
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * 3. Neither the name of onegui, Kendanware nor the names of its
 *    contributors may be used to endorse or promote products derived from
 *    this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.kendanware.onegui.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collection;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Enclosed.class)
public class FontSizeTest {

    @RunWith(Parameterized.class)
    public static class ParseValid {

        @Parameters(name = "{0}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] { //
                    { "10px", 10.0f, FontSizeType.PIXEL }, //
                    { "10", 10.0f, FontSizeType.RELATIVE }, //
                    { "1.5px", 1.5f, FontSizeType.PIXEL }, //
                    { "0.5", 0.5f, FontSizeType.RELATIVE }, //
                    { "100px", 100.0f, FontSizeType.PIXEL }, //
                    { "2.25", 2.25f, FontSizeType.RELATIVE } });
        }

        private final String value;
        private final float expectedSize;
        private final FontSizeType expectedType;

        public ParseValid(final String value, final float expectedSize, final FontSizeType expectedType) {
            this.value = value;
            this.expectedSize = expectedSize;
            this.expectedType = expectedType;
        }

        @Test
        public void testParse() {
            final FontSize fontSize = new FontSize(value);
            assertEquals(expectedSize, fontSize.getSize(), 0.001f);
            assertEquals(expectedType, fontSize.getType());
        }

        @Test
        public void testParseEqualsConstructor() {
            assertEquals(new FontSize(expectedSize, expectedType), new FontSize(value));
            assertEquals(new FontSize(expectedSize, expectedType).hashCode(), new FontSize(value).hashCode());
        }
    }

    @RunWith(Parameterized.class)
    public static class ParseInvalid {

        @Parameters(name = "{0}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] { //
                    { null }, //
                    { "" }, //
                    { "px" }, //
                    { "cookie" }, //
                    { "0" }, //
                    { "0px" }, //
                    { "-1" }, //
                    { "-1.5px" }, //
                    { "10PX" }, //
                    { "10em" } });
        }

        private final String value;

        public ParseInvalid(final String value) {
            this.value = value;
        }

        @Test(expected = IllegalArgumentException.class)
        public void testInvalid() {
            new FontSize(value);
        }
    }

    @RunWith(Parameterized.class)
    public static class InvalidSize {

        @Parameters(name = "{0}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] { //
                    { 0.0f }, //
                    { -0.0f }, //
                    { -1.0f }, //
                    { -Float.MAX_VALUE }, //
                    { Float.NEGATIVE_INFINITY } });
        }

        private final float size;

        public InvalidSize(final float size) {
            this.size = size;
        }

        @Test(expected = IllegalArgumentException.class)
        public void testPixel() {
            new FontSize(size, FontSizeType.PIXEL);
        }

        @Test(expected = IllegalArgumentException.class)
        public void testRelative() {
            new FontSize(size, FontSizeType.RELATIVE);
        }
    }

    @RunWith(Parameterized.class)
    public static class Constructor {

        @Parameters(name = "{0} {1}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] { //
                    { 1.0f, FontSizeType.PIXEL }, //
                    { 1.0f, FontSizeType.RELATIVE }, //
                    { 12.5f, FontSizeType.PIXEL }, //
                    { 0.001f, FontSizeType.RELATIVE } });
        }

        private final float size;
        private final FontSizeType type;

        public Constructor(final float size, final FontSizeType type) {
            this.size = size;
            this.type = type;
        }

        @Test
        public void testGetters() {
            final FontSize fontSize = new FontSize(size, type);
            assertEquals(size, fontSize.getSize(), 0.0f);
            assertSame(type, fontSize.getType());
        }

        @Test
        public void testEqualsAndHashCode() {
            final FontSize a = new FontSize(size, type);
            final FontSize b = new FontSize(size, type);
            assertEquals(a, a);
            assertEquals(a, b);
            assertEquals(b, a);
            assertEquals(a.hashCode(), b.hashCode());
        }

        @Test
        public void testNotEquals() {
            final FontSize a = new FontSize(size, type);
            final FontSizeType otherType = type == FontSizeType.PIXEL ? FontSizeType.RELATIVE : FontSizeType.PIXEL;

            assertNotEquals(a, new FontSize(size, otherType));
            assertNotEquals(a, new FontSize(size + 1.0f, type));
            assertNotEquals(a, null);
            assertNotEquals(a, "not a font size");
        }

        @Test
        public void testToString() {
            final String text = new FontSize(size, type).toString();
            assertTrue(text, text.contains("size=" + size));
            assertTrue(text, text.contains("type=" + type));
        }
    }

    public static class Defaults {

        @Test
        public void testDefaultSize() {
            assertEquals(1.0f, FontSize.DEFAULT_SIZE.getSize(), 0.0f);
            assertEquals(FontSizeType.RELATIVE, FontSize.DEFAULT_SIZE.getType());
        }
    }
}

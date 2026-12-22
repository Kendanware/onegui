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
        public void testConstructorWithValues() {
            final FontSize fontSize = new FontSize(expectedSize, expectedType);
            assertEquals(expectedSize, fontSize.getSize(), 0.001f);
            assertEquals(expectedType, fontSize.getType());
            assertEquals(new FontSize(value), fontSize);
            assertEquals(new FontSize(value).hashCode(), fontSize.hashCode());
        }
    }

    @RunWith(Parameterized.class)
    public static class ParseInvalid {

        @Parameters(name = "{0}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] { //
                    { null }, //
                    { "" }, //
                    { "cookie" }, //
                    { "px" }, //
                    { "abcpx" }, //
                    { "0" }, //
                    { "0px" }, //
                    { "-1" }, //
                    { "-10px" }, //
                    { "NaN" }, //
                    { "NaNpx" }, //
                    { "Infinity" }, //
                    { "Infinitypx" }, //
                    { "-Infinity" }, //
                    { "-Infinitypx" } });
        }

        private final String value;

        public ParseInvalid(final String value) {
            this.value = value;
        }

        @Test(expected = IllegalArgumentException.class)
        public void testInvalidString() {
            new FontSize(value);
        }
    }

    @RunWith(Parameterized.class)
    public static class InvalidSize {

        @Parameters(name = "{0}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] { { 0.0f }, { -0.1f }, { -1.0f }, { -100.0f }, { Float.NaN },
                    { Float.POSITIVE_INFINITY }, { Float.NEGATIVE_INFINITY } });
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

    public static class Misc {

        @Test
        public void testDefaultSize() {
            assertEquals(1.0f, FontSize.DEFAULT_SIZE.getSize(), 0.001f);
            assertEquals(FontSizeType.RELATIVE, FontSize.DEFAULT_SIZE.getType());
        }

        @Test
        public void testEqualsAndHashCode() {
            final FontSize a = new FontSize(10.0f, FontSizeType.PIXEL);
            assertEquals(a, a);
            assertEquals(a, new FontSize("10px"));
            assertEquals(a.hashCode(), new FontSize("10px").hashCode());
            assertNotEquals(a, new FontSize(11.0f, FontSizeType.PIXEL));
            assertNotEquals(a, new FontSize(10.0f, FontSizeType.RELATIVE));
            assertNotEquals(a, null);
            assertNotEquals(a, "10px");
        }

        @Test
        public void testToString() {
            assertEquals("FontSize [size=10.0, type=PIXEL]", new FontSize("10px").toString());
        }

        @Test
        public void testDetectType() {
            assertSame(FontSizeType.PIXEL, FontSizeType.detectType("5px"));
            assertSame(FontSizeType.RELATIVE, FontSizeType.detectType("5"));
        }
    }
}

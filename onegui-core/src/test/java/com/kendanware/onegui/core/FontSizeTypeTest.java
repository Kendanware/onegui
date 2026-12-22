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

import java.util.Arrays;
import java.util.Collection;

import org.junit.Assert;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Enclosed.class)
public class FontSizeTypeTest {

    @RunWith(Parameterized.class)
    public static class ValidValueTest {

        @Parameters(name = "{0} -> {1} {2}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] {
                    { "1.0px", FontSizeType.PIXEL, 1.0f },
                    { "12px", FontSizeType.PIXEL, 12.0f },
                    { "-2.5px", FontSizeType.PIXEL, -2.5f },
                    { "1.0", FontSizeType.RELATIVE, 1.0f },
                    { "3", FontSizeType.RELATIVE, 3.0f },
                    { "0.25", FontSizeType.RELATIVE, 0.25f } });
        }

        private final String input;
        private final FontSizeType type;
        private final float value;

        public ValidValueTest(final String input, final FontSizeType type, final float value) {
            this.input = input;
            this.type = type;
            this.value = value;
        }

        @Test
        public void testDetectType() {
            Assert.assertEquals(type, FontSizeType.detectType(input));
        }

        @Test
        public void testParseValue() {
            Assert.assertEquals(value, type.parseValue(input), 0.001f);
        }

        @Test
        public void testDetectAndParse() {
            Assert.assertEquals(value, FontSizeType.detectType(input).parseValue(input), 0.001f);
        }
    }

    @RunWith(Parameterized.class)
    public static class InvalidValueTest {

        @Parameters(name = "{0} {1}")
        public static Collection<Object[]> data() {
            return Arrays.asList(new Object[][] {
                    { FontSizeType.PIXEL, "1.0" },
                    { FontSizeType.PIXEL, "" },
                    { FontSizeType.PIXEL, "px" },
                    { FontSizeType.PIXEL, "abcpx" },
                    { FontSizeType.RELATIVE, "" },
                    { FontSizeType.RELATIVE, "abc" },
                    { FontSizeType.RELATIVE, "1.0px" } });
        }

        private final FontSizeType type;
        private final String input;

        public InvalidValueTest(final FontSizeType type, final String input) {
            this.type = type;
            this.input = input;
        }

        @Test(expected = IllegalArgumentException.class)
        public void testParseValueInvalid() {
            type.parseValue(input);
        }
    }

    public static class MiscTest {

        @Test(expected = IllegalArgumentException.class)
        public void testDetectTypeNull() {
            FontSizeType.detectType(null);
        }

        @Test
        public void testDetectTypeEmptyIsRelative() {
            Assert.assertEquals(FontSizeType.RELATIVE, FontSizeType.detectType(""));
        }

        @Test
        public void testSuffix() {
            Assert.assertEquals("px", FontSizeType.PIXEL.getSuffix());
            Assert.assertEquals("", FontSizeType.RELATIVE.getSuffix());
        }
    }
}

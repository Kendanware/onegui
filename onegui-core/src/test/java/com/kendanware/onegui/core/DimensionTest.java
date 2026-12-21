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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DimensionTest {

    @Test
    public void test() {
        assertEquals(new Dimension(DimensionType.PERCENT, 1.0f), new Dimension("1.0%"));
        assertEquals(new Dimension(DimensionType.PERCENT_HEIGHT, 1.0f), new Dimension("1.0%h"));
        assertEquals(new Dimension(DimensionType.PERCENT_WIDTH, 1.0f), new Dimension("1.0%w"));
        assertEquals(new Dimension(DimensionType.PIXEL, 1.0f), new Dimension("1.0px"));

        final Dimension dimension = new Dimension(DimensionType.PIXEL, 1.0f);

        assertEquals(1.0f, dimension.getSize(), 0.001f);
        assertEquals(DimensionType.PIXEL, dimension.getType());
    }

    @Test
    public void testZero() {
        assertEquals(DimensionType.PIXEL, Dimension.ZERO.getType());
        assertEquals(0.0f, Dimension.ZERO.getSize(), 0.0f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullType() {
        new Dimension(null, 1.0f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullString() {
        new Dimension(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmptyString() {
        new Dimension("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testStringWithoutSuffix() {
        new Dimension("1.0");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testStringNotANumber() {
        new Dimension("abcpx");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPercentTooLarge() {
        new Dimension("100.5%");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPercentNegative() {
        new Dimension("-1%w");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPixelTooLarge() {
        new Dimension("32768px");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPixelNaN() {
        new Dimension("NaNpx");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPercentNaN() {
        new Dimension("NaN%");
    }

    @Test
    public void testStringRangeBoundaries() {
        assertEquals(-32768f, new Dimension("-32768px").getSize(), 0.0f);
        assertEquals(32767f, new Dimension("32767px").getSize(), 0.0f);
        assertEquals(0f, new Dimension("0%h").getSize(), 0.0f);
        assertEquals(100f, new Dimension("100%h").getSize(), 0.0f);
    }

    @Test
    public void testEqualsAndHashCode() {
        final Dimension a = new Dimension(DimensionType.PIXEL, 2.0f);
        final Dimension b = new Dimension("2px");

        assertTrue(a.equals(a));
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, new Dimension(DimensionType.PIXEL, 3.0f));
        assertNotEquals(a, new Dimension(DimensionType.PERCENT, 2.0f));
        assertFalse(a.equals(null));
        assertFalse(a.equals("2px"));
    }

    @Test
    public void testToString() {
        final String text = new Dimension(DimensionType.PERCENT, 5.0f).toString();

        assertTrue(text, text.contains("PERCENT"));
        assertTrue(text, text.contains("5.0"));
    }
}

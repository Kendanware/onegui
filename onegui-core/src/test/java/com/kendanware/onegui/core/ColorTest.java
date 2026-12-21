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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashSet;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

public class ColorTest {

    private static final float RED_1 = 0.1f;
    private static final float GREEN_1 = 0.2f;
    private static final float BLUE_1 = 0.3f;
    private static final float ALPHA_1 = 1.0f;

    private static final float LOW_VALUE = -0.01f;
    private static final float HIGH_VALUE = 1.01f;

    @Test
    public void testColorFloatFloatFloatFloat() {
        final Color color = new Color(ColorTest.RED_1, ColorTest.GREEN_1, ColorTest.BLUE_1, ColorTest.ALPHA_1);

        Assert.assertEquals(ColorTest.RED_1, color.getRed(), 0.001f);
        Assert.assertEquals(ColorTest.GREEN_1, color.getGreen(), 0.001f);
        Assert.assertEquals(ColorTest.BLUE_1, color.getBlue(), 0.001f);
        Assert.assertEquals(ColorTest.ALPHA_1, color.getAlpha(), 0.001f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorFloatFloatFloatFloatRangesLowRed() {
        new Color(ColorTest.LOW_VALUE, ColorTest.GREEN_1, ColorTest.BLUE_1, ColorTest.ALPHA_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorFloatFloatFloatFloatRangesHighRed() {
        new Color(ColorTest.HIGH_VALUE, ColorTest.GREEN_1, ColorTest.BLUE_1, ColorTest.ALPHA_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorFloatFloatFloatFloatRangesLowGreen() {
        new Color(ColorTest.RED_1, ColorTest.LOW_VALUE, ColorTest.BLUE_1, ColorTest.ALPHA_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorFloatFloatFloatFloatRangesHighGreen() {
        new Color(ColorTest.RED_1, ColorTest.HIGH_VALUE, ColorTest.BLUE_1, ColorTest.ALPHA_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorFloatFloatFloatFloatRangesLowBlue() {
        new Color(ColorTest.RED_1, ColorTest.GREEN_1, ColorTest.LOW_VALUE, ColorTest.ALPHA_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorFloatFloatFloatFloatRangesHighBlue() {
        new Color(ColorTest.RED_1, ColorTest.GREEN_1, ColorTest.HIGH_VALUE, ColorTest.ALPHA_1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorFloatFloatFloatFloatRangesLowAlpha() {
        new Color(ColorTest.RED_1, ColorTest.GREEN_1, ColorTest.BLUE_1, ColorTest.LOW_VALUE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorFloatFloatFloatFloatRangesHighAlpha() {
        new Color(ColorTest.RED_1, ColorTest.GREEN_1, ColorTest.BLUE_1, ColorTest.HIGH_VALUE);
    }

    @Test
    public void testColorString() {
        final Color color = new Color("#1a344Eff");

        Assert.assertEquals(ColorTest.RED_1, color.getRed(), 0.01f);
        Assert.assertEquals(ColorTest.GREEN_1, color.getGreen(), 0.01f);
        Assert.assertEquals(ColorTest.BLUE_1, color.getBlue(), 0.01f);
        Assert.assertEquals(ColorTest.ALPHA_1, color.getAlpha(), 0.01f);

        final Color colorWhite = new Color("#ffffffff");

        Assert.assertEquals(1.0f, colorWhite.getRed(), 0.01f);
        Assert.assertEquals(1.0f, colorWhite.getGreen(), 0.01f);
        Assert.assertEquals(1.0f, colorWhite.getBlue(), 0.01f);
        Assert.assertEquals(1.0f, colorWhite.getAlpha(), 0.01f);

        final Color colorTransparent = new Color("#00000000");

        Assert.assertEquals(0.0f, colorTransparent.getRed(), 0.01f);
        Assert.assertEquals(0.0f, colorTransparent.getGreen(), 0.01f);
        Assert.assertEquals(0.0f, colorTransparent.getBlue(), 0.01f);
        Assert.assertEquals(0.0f, colorTransparent.getAlpha(), 0.01f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorStringRangesNoHash() {
        new Color("1a344Eff");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorStringRangesInvalidHex() {
        new Color("#1a344Efh");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorStringRangesTooShortHex() {
        new Color("#1a344E");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorStringRangesNull() {
        new Color(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testColorStringRangesEmpty() {
        new Color("");
    }

    @Test
    public void testSerializable() throws Exception {

        final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        final ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteArrayOutputStream);

        final Color color = new Color(0.0f, 0.5f, 1.0f, 0.8f);

        objectOutputStream.writeObject(color);
        objectOutputStream.close();

        final ObjectInputStream objectInputStream = new ObjectInputStream(new ByteArrayInputStream(byteArrayOutputStream.toByteArray()));

        final Color copy = (Color) objectInputStream.readObject();

        Assert.assertEquals(color, copy);
        objectInputStream.close();
    }

    @Test
    public void testEqualsAndHash() {
        final Color color = new Color(0.0f, 0.5f, 1.0f, 0.8f);
        final Color colorSimilar = new Color(0.0f, 0.5f, 1.0f, 0.8f);
        final Color color1 = new Color(0.9f, 0.5f, 1.0f, 0.8f);
        final Color color2 = new Color(0.0f, 0.6f, 1.0f, 0.8f);
        final Color color3 = new Color(0.0f, 0.5f, 0.9f, 0.8f);
        final Color color4 = new Color(0.0f, 0.5f, 1.0f, 0.9f);

        Assert.assertTrue(color.equals(colorSimilar));
        Assert.assertFalse(color.equals(color1));
        Assert.assertFalse(color.equals(color2));
        Assert.assertFalse(color.equals(color3));
        Assert.assertFalse(color.equals(color4));

        final Set<Color> set = new HashSet<Color>();

        set.add(color);
        set.add(color1);
        set.add(color2);
        set.add(color3);
        set.add(color4);

        Assert.assertEquals(5, set.size());

        set.add(colorSimilar);
        Assert.assertEquals(5, set.size());
    }

    @Test
    public void testClone() throws Exception {
        final Color color = new Color(0.0f, 0.5f, 1.0f, 0.8f);
        final Color colorSimilar = ((Color) color.clone());

        Assert.assertSame(color, colorSimilar);
    }

    @Test
    public void testStaticColors() {

        Assert.assertEquals(Color.AQUA, new Color("aqua"));
        Assert.assertEquals(Color.BLACK, new Color("black"));
        Assert.assertEquals(Color.BLUE, new Color("blue"));
        Assert.assertEquals(Color.FUCHSIA, new Color("fuchsia"));
        Assert.assertEquals(Color.GRAY, new Color("gray"));
        Assert.assertEquals(Color.GREEN, new Color("green"));
        Assert.assertEquals(Color.LIME, new Color("lime"));
        Assert.assertEquals(Color.MAROON, new Color("maroon"));
        Assert.assertEquals(Color.NAVY, new Color("navy"));
        Assert.assertEquals(Color.OLIVE, new Color("olive"));
        Assert.assertEquals(Color.PURPLE, new Color("purple"));
        Assert.assertEquals(Color.RED, new Color("red"));
        Assert.assertEquals(Color.SILVER, new Color("silver"));
        Assert.assertEquals(Color.TEAL, new Color("teal"));
        Assert.assertEquals(Color.TRANSPARENT, new Color("transparent"));
        Assert.assertEquals(Color.WHITE, new Color("white"));
        Assert.assertEquals(Color.YELLOW, new Color("yellow"));
    }

    private static void assertColor(final Color color, final float red, final float green, final float blue, final float alpha) {
        Assert.assertEquals(red, color.getRed(), 0.0001f);
        Assert.assertEquals(green, color.getGreen(), 0.0001f);
        Assert.assertEquals(blue, color.getBlue(), 0.0001f);
        Assert.assertEquals(alpha, color.getAlpha(), 0.0001f);
    }

    @Test
    public void testDefaultConstructor() {
        final Color color = new Color();

        ColorTest.assertColor(color, 0f, 0f, 0f, 1f);
        Assert.assertEquals(Color.BLACK, color);
    }

    @Test
    public void testBoundaryValuesAccepted() {
        ColorTest.assertColor(new Color(0f, 0f, 0f, 0f), 0f, 0f, 0f, 0f);
        ColorTest.assertColor(new Color(1f, 1f, 1f, 1f), 1f, 1f, 1f, 1f);
    }

    @Test
    public void testHexChannelOrderAndAlpha() {
        ColorTest.assertColor(new Color("#ff00007f"), 1f, 0f, 0f, 127 / 255f);
        ColorTest.assertColor(new Color("#00ff0000"), 0f, 1f, 0f, 0f);
        ColorTest.assertColor(new Color("#0000ff00"), 0f, 0f, 1f, 0f);
    }

    @Test
    public void testHexUpperCase() {
        ColorTest.assertColor(new Color("#FF00FF80"), 1f, 0f, 1f, 128 / 255f);
    }

    @Test
    public void testHexSignBit() {
        ColorTest.assertColor(new Color("#80808080"), 128 / 255f, 128 / 255f, 128 / 255f, 128 / 255f);
        ColorTest.assertColor(new Color("#ffffffff"), 1f, 1f, 1f, 1f);
        ColorTest.assertColor(new Color("#fe000000"), 254 / 255f, 0f, 0f, 0f);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHexTooLong() {
        new Color("#ffffffff0");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHexHashOnly() {
        new Color("#");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHexZeroXPrefix() {
        new Color("0xffffffff");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testHexZeroXPrefixWithHash() {
        new Color("#0xffffff");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnknownName() {
        new Color("notacolor");
    }

    /** Pins current behaviour: the name lookup is case-sensitive, so upper-case names are rejected. */
    @Test(expected = IllegalArgumentException.class)
    public void testNamedColorIsCaseSensitive() {
        new Color("RED");
    }

    @Test
    public void testStaticColorValues() {
        ColorTest.assertColor(Color.TRANSPARENT, 0f, 0f, 0f, 0f);
        ColorTest.assertColor(Color.WHITE, 1f, 1f, 1f, 1f);
        ColorTest.assertColor(Color.SILVER, 192 / 255f, 192 / 255f, 192 / 255f, 1f);
        ColorTest.assertColor(Color.GRAY, 128 / 255f, 128 / 255f, 128 / 255f, 1f);
        ColorTest.assertColor(Color.BLACK, 0f, 0f, 0f, 1f);
        ColorTest.assertColor(Color.RED, 1f, 0f, 0f, 1f);
        ColorTest.assertColor(Color.MAROON, 128 / 255f, 0f, 0f, 1f);
        ColorTest.assertColor(Color.YELLOW, 1f, 1f, 0f, 1f);
        ColorTest.assertColor(Color.OLIVE, 128 / 255f, 128 / 255f, 0f, 1f);
        ColorTest.assertColor(Color.LIME, 0f, 1f, 0f, 1f);
        ColorTest.assertColor(Color.GREEN, 0f, 128 / 255f, 0f, 1f);
        ColorTest.assertColor(Color.AQUA, 0f, 1f, 1f, 1f);
        ColorTest.assertColor(Color.TEAL, 0f, 128 / 255f, 128 / 255f, 1f);
        ColorTest.assertColor(Color.BLUE, 0f, 0f, 1f, 1f);
        ColorTest.assertColor(Color.NAVY, 0f, 0f, 128 / 255f, 1f);
        ColorTest.assertColor(Color.FUCHSIA, 1f, 0f, 1f, 1f);
        ColorTest.assertColor(Color.PURPLE, 128 / 255f, 0f, 128 / 255f, 1f);
    }

    @Test
    public void testEqualsEdgeCases() {
        final Color color = new Color(0.0f, 0.5f, 1.0f, 0.8f);

        Assert.assertTrue(color.equals(color));
        Assert.assertFalse(color.equals(null));
        Assert.assertFalse(color.equals("not a color"));
    }

    @Test
    public void testHashCodeConsistentWithEquals() {
        final Color color = new Color(0.0f, 0.5f, 1.0f, 0.8f);
        final Color similar = new Color(0.0f, 0.5f, 1.0f, 0.8f);

        Assert.assertEquals(color, similar);
        Assert.assertEquals(color.hashCode(), similar.hashCode());
    }

    @Test
    public void testHexEqualsFloatBuilt() {
        final Color fromHex = new Color("#ff8000ff");
        final Color fromFloats = new Color(255 / 255f, 128 / 255f, 0 / 255f, 255 / 255f);

        Assert.assertEquals(fromFloats, fromHex);
        Assert.assertEquals(fromFloats.hashCode(), fromHex.hashCode());
    }

    @Test
    public void testToString() {
        final Color color = new Color(0.25f, 0.5f, 0.75f, 1.0f);

        Assert.assertEquals("Color [red=0.25, green=0.5, blue=0.75, alpha=1.0]", color.toString());
    }

    private static void assertRangeMessage(final String channel, final float r, final float g, final float b, final float a) {
        try {
            new Color(r, g, b, a);
            Assert.fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            Assert.assertTrue(e.getMessage(), e.getMessage().contains(channel));
        }
    }

    @Test
    public void testRangeMessageNamesChannel() {
        ColorTest.assertRangeMessage("red", ColorTest.HIGH_VALUE, ColorTest.GREEN_1, ColorTest.BLUE_1, ColorTest.ALPHA_1);
        ColorTest.assertRangeMessage("green", ColorTest.RED_1, ColorTest.LOW_VALUE, ColorTest.BLUE_1, ColorTest.ALPHA_1);
        ColorTest.assertRangeMessage("blue", ColorTest.RED_1, ColorTest.GREEN_1, ColorTest.HIGH_VALUE, ColorTest.ALPHA_1);
        ColorTest.assertRangeMessage("alpha", ColorTest.RED_1, ColorTest.GREEN_1, ColorTest.BLUE_1, ColorTest.LOW_VALUE);
    }

    @Test
    public void testInvalidFormatMessage() {
        try {
            new Color("#zz");
            Assert.fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            Assert.assertTrue(e.getMessage(), e.getMessage().contains("#zz"));
        }
    }

}
